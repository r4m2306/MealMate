package com.ram.mealmate.ui.screens.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.R
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailTouched: Boolean = false,
    val passwordTouched: Boolean = false,
    val submitAttempted: Boolean = false,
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
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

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
            authRepository.login(state.email, state.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, loggedIn = true) } }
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
}
