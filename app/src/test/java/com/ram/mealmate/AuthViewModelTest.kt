package com.ram.mealmate

import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.ui.screens.auth.LoginViewModel
import com.ram.mealmate.ui.screens.auth.SignUpViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** A submit that passes validation is recognised by isLoading: the sign-in request was queued. */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val authRepository = AuthRepository(authProvider = { error("Tests must not reach Firebase") })

    // Queues coroutines without running them, so submit() stops right before the request.
    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun login_noErrorsBeforeTypingOrSubmit() {
        val vm = LoginViewModel(authRepository, FakeSavedAccountStore())
        assertNull(vm.uiState.value.emailError)
        assertNull(vm.uiState.value.passwordError)
    }

    @Test
    fun login_errorsAppearAfterTyping() {
        val vm = LoginViewModel(authRepository, FakeSavedAccountStore())
        vm.onEmailChange("ram@")
        assertEquals(R.string.error_email_invalid, vm.uiState.value.emailError)
        assertNull(vm.uiState.value.passwordError) // untouched field stays quiet
    }

    @Test
    fun login_submitRevealsErrorsAndRejectsInvalid() {
        val vm = LoginViewModel(authRepository, FakeSavedAccountStore())
        vm.submit()
        assertFalse(vm.uiState.value.isLoading)
        assertEquals(R.string.error_email_invalid, vm.uiState.value.emailError)
        assertEquals(R.string.error_password_short, vm.uiState.value.passwordError)
    }

    @Test
    fun login_validInputSubmits() {
        val vm = LoginViewModel(authRepository, FakeSavedAccountStore())
        vm.onEmailChange("ram@mealmate.app")
        vm.onPasswordChange("12345678")
        vm.submit()
        assertTrue(vm.uiState.value.isLoading)
    }

    @Test
    fun signUp_requiresMatchingPasswordsAndTerms() {
        val vm = SignUpViewModel(authRepository, FakeSavedAccountStore())
        vm.onFullNameChange("Ram")
        vm.onEmailChange("ram@mealmate.app")
        vm.onPasswordChange("12345678")
        vm.onConfirmPasswordChange("12345679")
        vm.submit()
        assertFalse(vm.uiState.value.isLoading)
        assertEquals(R.string.error_password_mismatch, vm.uiState.value.confirmPasswordError)
        assertEquals(R.string.error_terms_required, vm.uiState.value.termsError)

        vm.onConfirmPasswordChange("12345678")
        vm.onTermsCheckedChange(true)
        vm.submit()
        assertTrue(vm.uiState.value.isLoading)
    }
}
