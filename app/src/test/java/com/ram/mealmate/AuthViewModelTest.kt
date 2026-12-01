package com.ram.mealmate

import com.ram.mealmate.ui.screens.auth.LoginViewModel
import com.ram.mealmate.ui.screens.auth.SignUpViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthViewModelTest {

    @Test
    fun login_noErrorsBeforeTypingOrSubmit() {
        val vm = LoginViewModel()
        assertNull(vm.uiState.value.emailError)
        assertNull(vm.uiState.value.passwordError)
    }

    @Test
    fun login_errorsAppearAfterTyping() {
        val vm = LoginViewModel()
        vm.onEmailChange("ram@")
        assertEquals(R.string.error_email_invalid, vm.uiState.value.emailError)
        assertNull(vm.uiState.value.passwordError) // untouched field stays quiet
    }

    @Test
    fun login_submitRevealsErrorsAndRejectsInvalid() {
        val vm = LoginViewModel()
        assertFalse(vm.submit())
        assertEquals(R.string.error_email_invalid, vm.uiState.value.emailError)
        assertEquals(R.string.error_password_short, vm.uiState.value.passwordError)
    }

    @Test
    fun login_validInputSubmits() {
        val vm = LoginViewModel()
        vm.onEmailChange("ram@mealmate.app")
        vm.onPasswordChange("12345678")
        assertTrue(vm.submit())
    }

    @Test
    fun signUp_requiresMatchingPasswordsAndTerms() {
        val vm = SignUpViewModel()
        vm.onFullNameChange("Ram")
        vm.onEmailChange("ram@mealmate.app")
        vm.onPasswordChange("12345678")
        vm.onConfirmPasswordChange("12345679")
        assertFalse(vm.submit())
        assertEquals(R.string.error_password_mismatch, vm.uiState.value.confirmPasswordError)
        assertEquals(R.string.error_terms_required, vm.uiState.value.termsError)

        vm.onConfirmPasswordChange("12345678")
        vm.onTermsCheckedChange(true)
        assertTrue(vm.submit())
    }
}
