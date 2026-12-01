package com.ram.mealmate

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.data.SavedAccount
import com.ram.mealmate.data.SavedAccountStore
import com.ram.mealmate.ui.screens.auth.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeSavedAccountStore(var account: SavedAccount? = null) : SavedAccountStore {
    override suspend fun load() = account
    override suspend fun save(account: SavedAccount) { this.account = account }
    override suspend fun clear() { account = null }
}

@OptIn(ExperimentalCoroutinesApi::class)
class RememberMeTest {

    private val store = FakeSavedAccountStore()
    private var result: Result<*> = Result.success(Unit)
    private val attempts = mutableListOf<Pair<String, String>>()

    private fun viewModel() = LoginViewModel(
        authRepository = AuthRepository(authProvider = { error("Tests must not reach Firebase") }),
        savedAccount = store,
        signIn = { email, password ->
            attempts += email to password
            result
        },
    )

    private fun LoginViewModel.logIn(remember: Boolean, email: String = "a@b.co") {
        onEmailChange(" $email ")
        onPasswordChange("12345678")
        onRememberMeChange(remember)
        submit()
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun savesOnlyWhenChecked() {
        viewModel().logIn(remember = false)
        assertNull(store.account)
        viewModel().logIn(remember = true)
        assertEquals("a@b.co", store.account?.email)
        assertEquals("12345678", store.account?.password)
    }

    @Test
    fun failedLoginSavesNothing() {
        result = Result.failure<Unit>(IllegalStateException())
        viewModel().logIn(remember = true)
        assertNull(store.account)
    }

    @Test
    fun continueAsSavedLogsInWithOneTap() {
        store.account = SavedAccount("a@b.co", "12345678")
        val vm = viewModel()
        assertEquals("a@b.co", vm.uiState.value.savedEmail)
        vm.onContinueAsSaved()
        assertEquals(listOf("a@b.co" to "12345678"), attempts)
        assertTrue(vm.uiState.value.loggedIn)
    }

    @Test
    fun uncheckedForgetsSameAccountOnly() {
        store.account = SavedAccount("a@b.co", "12345678")
        viewModel().logIn(remember = false, email = "other@b.co")
        assertEquals("a@b.co", store.account?.email)
        viewModel().logIn(remember = false, email = "a@b.co")
        assertNull(store.account)
    }

    @Test
    fun rejectedPasswordIsForgottenButNetworkErrorIsNot() {
        store.account = SavedAccount("a@b.co", "12345678")
        val vm = viewModel()
        result = Result.failure<Unit>(FirebaseNetworkException("offline"))
        vm.onContinueAsSaved()
        assertEquals(R.string.error_network, vm.uiState.value.errorMessage)
        assertEquals("a@b.co", vm.uiState.value.savedEmail)

        result = Result.failure<Unit>(FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "bad"))
        vm.onContinueAsSaved()
        assertNull(store.account)
        assertNull(vm.uiState.value.savedEmail)
        assertEquals("a@b.co", vm.uiState.value.email)
        assertFalse(vm.uiState.value.loggedIn)
    }

    @Test
    fun forgetRemovesTheAccount() {
        store.account = SavedAccount("a@b.co", "12345678")
        val vm = viewModel()
        vm.onForgetSaved()
        assertNull(store.account)
        assertNull(vm.uiState.value.savedEmail)
    }
}
