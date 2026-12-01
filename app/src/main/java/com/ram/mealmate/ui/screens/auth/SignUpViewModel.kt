package com.ram.mealmate.ui.screens.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class SignUpUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val rememberMe: Boolean = false,
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val fullNameTouched: Boolean = false,
    val emailTouched: Boolean = false,
    val passwordTouched: Boolean = false,
    val confirmPasswordTouched: Boolean = false,
    val submitAttempted: Boolean = false,
    val isLoading: Boolean = false,
    @get:StringRes val errorMessage: Int? = null,
    val signedUp: Boolean = false,
) {
    @get:StringRes
    val fullNameError: Int?
        get() = if (fullNameTouched || submitAttempted) AuthValidator.fullName(fullName) else null

    @get:StringRes
    val emailError: Int?
        get() = if (emailTouched || submitAttempted) AuthValidator.email(email) else null

    @get:StringRes
    val passwordError: Int?
        get() = if (passwordTouched || submitAttempted) AuthValidator.password(password) else null

    @get:StringRes
    val confirmPasswordError: Int?
        get() = if (confirmPasswordTouched || submitAttempted) {
            AuthValidator.confirmPassword(password, confirmPassword)
        } else {
            null
        }

    // The checkbox has nothing to "type", so its error only appears after a submit attempt.
    @get:StringRes
    val termsError: Int?
        get() = if (submitAttempted) AuthValidator.terms(termsAccepted) else null

    val isValid: Boolean
        get() = AuthValidator.fullName(fullName) == null &&
            AuthValidator.email(email) == null &&
            AuthValidator.password(password) == null &&
            AuthValidator.confirmPassword(password, confirmPassword) == null &&
            AuthValidator.terms(termsAccepted) == null
}

class SignUpViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val savedAccount: SavedAccountStore = Repositories.savedAccount,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) =
        _uiState.update { it.copy(fullName = value, fullNameTouched = true, errorMessage = null) }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailTouched = true, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordTouched = true, errorMessage = null) }

    fun onConfirmPasswordChange(value: String) =
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordTouched = true, errorMessage = null) }

    fun onTermsCheckedChange(checked: Boolean) = _uiState.update { it.copy(termsAccepted = checked) }

    fun onRememberMeChange(checked: Boolean) = _uiState.update { it.copy(rememberMe = checked) }

    fun onTogglePasswordVisibility() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onToggleConfirmPasswordVisibility() =
        _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }

    /** Validates the form and, if valid, creates the Firebase account. Success sets [SignUpUiState.signedUp]. */
    fun submit() {
        _uiState.update { it.copy(submitAttempted = true, errorMessage = null) }
        val state = _uiState.value
        if (!state.isValid || state.isLoading) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            authRepository.signUp(state.fullName, state.email, state.password)
                .onSuccess {
                    if (state.rememberMe) savedAccount.save(SavedAccount(state.email.trim(), state.password))
                    _uiState.update { it.copy(isLoading = false, signedUp = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.toUserMessage()) }
                }
        }
    }
}
