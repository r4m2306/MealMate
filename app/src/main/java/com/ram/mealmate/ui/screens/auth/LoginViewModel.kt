package com.ram.mealmate.ui.screens.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.R
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.data.SavedAccount
import com.ram.mealmate.data.SavedAccountStore
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** @property savedEmail the remembered account, offered as a one-tap login; null when there is none. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailTouched: Boolean = false,
    val passwordTouched: Boolean = false,
    val submitAttempted: Boolean = false,
    val rememberMe: Boolean = false,
    val savedEmail: String? = null,
    val isLoading: Boolean = false,
    @get:StringRes val errorMessage: Int? = null,
    val loggedIn: Boolean = false,
    val resetPassword: ResetPasswordState? = null,
) {
    // Errors are only surfaced once the user has typed in the field or pressed Login.
    @get:StringRes
    val emailError: Int?
        get() = if (emailTouched || submitAttempted) AuthValidator.email(email) else null

    @get:StringRes
    val passwordError: Int?
        get() = if (passwordTouched || submitAttempted) AuthValidator.password(password) else null

    val isValid: Boolean
        get() = AuthValidator.email(email) == null && AuthValidator.password(password) == null
}

/** State of the "Forgot password?" dialog; null in [LoginUiState] when the dialog is closed. */
data class ResetPasswordState(
    val email: String = "",
    val isSending: Boolean = false,
    @get:StringRes val errorMessage: Int? = null,
    val emailSent: Boolean = false,
)

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val savedAccount: SavedAccountStore = Repositories.savedAccount,
    private val signIn: suspend (email: String, password: String) -> Result<*> = authRepository::login,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val email = savedAccount.load()?.email
            _uiState.update { it.copy(savedEmail = email) }
        }
    }

    fun onRememberMeChange(checked: Boolean) = _uiState.update { it.copy(rememberMe = checked) }

    /** Logs in with the remembered account. */
    fun onContinueAsSaved() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            // The password is only read now, so it never sits in the UI state.
            val account = savedAccount.load()
            if (account == null) {
                _uiState.update { it.copy(isLoading = false, savedEmail = null) }
                return@launch
            }
            signIn(account.email, account.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, loggedIn = true) } }
                .onFailure { e ->
                    val message = e.toUserMessage()
                    _uiState.update { it.copy(isLoading = false, errorMessage = message) }
                    // The saved password will never work again: fall back to typing it.
                    if (message in REJECTED_ACCOUNT) {
                        savedAccount.clear()
                        _uiState.update {
                            it.copy(savedEmail = null, email = account.email, password = "", rememberMe = true)
                        }
                    }
                }
        }
    }

    fun onForgetSaved() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            savedAccount.clear()
            _uiState.update { it.copy(savedEmail = null) }
        }
    }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailTouched = true, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordTouched = true, errorMessage = null) }

    fun onTogglePasswordVisibility() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    /** Validates the form and, if valid, signs in with Firebase. Success sets [LoginUiState.loggedIn]. */
    fun submit() {
        _uiState.update { it.copy(submitAttempted = true, errorMessage = null) }
        val state = _uiState.value
        if (!state.isValid || state.isLoading) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            signIn(state.email, state.password)
                .onSuccess {
                    val email = state.email.trim()
                    if (state.rememberMe) {
                        savedAccount.save(SavedAccount(email, state.password))
                    } else if (email.equals(state.savedEmail, ignoreCase = true)) {
                        savedAccount.clear()
                    }
                    _uiState.update { it.copy(isLoading = false, loggedIn = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.toUserMessage()) }
                }
        }
    }

    // --- Forgot password ---

    fun onForgotPasswordClick() =
        _uiState.update { it.copy(resetPassword = ResetPasswordState(email = it.email.trim())) }

    fun onResetEmailChange(value: String) =
        _uiState.update { s -> s.copy(resetPassword = s.resetPassword?.copy(email = value, errorMessage = null)) }

    fun onDismissResetDialog() = _uiState.update { it.copy(resetPassword = null) }

    fun sendPasswordReset() {
        val reset = _uiState.value.resetPassword ?: return
        if (reset.isSending) return
        val emailError = AuthValidator.email(reset.email)
        if (emailError != null) {
            _uiState.update { it.copy(resetPassword = reset.copy(errorMessage = emailError)) }
            return
        }
        _uiState.update { it.copy(resetPassword = reset.copy(isSending = true, errorMessage = null)) }
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset(reset.email)
            _uiState.update { s ->
                val current = s.resetPassword ?: return@update s
                s.copy(
                    resetPassword = result.fold(
                        onSuccess = { current.copy(isSending = false, emailSent = true) },
                        onFailure = { e ->
                            // Don't reveal whether an account exists for this email.
                            val msg = e.toUserMessage().takeUnless { it == R.string.error_user_not_found }
                            if (msg == null) current.copy(isSending = false, emailSent = true)
                            else current.copy(isSending = false, errorMessage = msg)
                        },
                    ),
                )
            }
        }
    }

    private companion object {
        val REJECTED_ACCOUNT =
            setOf(R.string.error_wrong_credentials, R.string.error_user_not_found, R.string.error_user_disabled)
    }
}
