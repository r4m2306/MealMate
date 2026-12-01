package com.ram.mealmate

import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.data.DefaultProfileRepository
import com.ram.mealmate.data.FakeFoodCastRepository
import com.ram.mealmate.data.FakeMealTrackerRepository
import com.ram.mealmate.data.FakeRecipeCatalogRepository
import com.ram.mealmate.data.SettingsRepository
import com.ram.mealmate.domain.DietaryPreference
import com.ram.mealmate.domain.ThemeMode
import com.ram.mealmate.domain.UserProfile
import com.ram.mealmate.ui.profile.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileTest {

    private var user = "ram"
    private var nameResult: Result<Unit> = Result.success(Unit)
    private val sentNames = mutableListOf<String>()
    private val profiles = DefaultProfileRepository(
        userKey = { user },
        loadAccount = { UserProfile(name = user, email = "$user@example.com") },
        updateAccountName = { name ->
            sentNames += name
            nameResult
        },
    )
    private val foodCast = FakeFoodCastRepository(userKey = { user }, userName = { user })
    private val catalog = FakeRecipeCatalogRepository(userKey = { user })

    private val settings = object : SettingsRepository {
        override val themeMode = MutableStateFlow(ThemeMode.System)
        override fun setThemeMode(mode: ThemeMode) { themeMode.value = mode }
    }

    private val viewModel by lazy {
        ProfileViewModel(
            profileRepository = profiles,
            catalog = catalog,
            foodCast = foodCast,
            tracker = FakeMealTrackerRepository(userKey = { user }),
            authRepository = AuthRepository(authProvider = { error("Tests must not reach Firebase") }),
            settings = settings,
        )
    }
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun stats_countOwnPostsSavedAndWatched() = runBlocking {
        assertTrue(state.posts.isEmpty())
        foodCast.createPost("Adobo night", emptyList(), photoUri = null)
        foodCast.markWatched("live-1")
        foodCast.markWatched("live-1")
        catalog.setSaved("classic-pizza", true)
        assertEquals(listOf("Adobo night"), state.posts.map { it.caption })
        assertEquals(1, state.streamsWatched)
        assertEquals(listOf("classic-pizza"), state.savedRecipes.map { it.id })
        viewModel.onUnsave("classic-pizza")
        assertTrue(state.savedRecipes.isEmpty())
    }

    @Test
    fun rename_rejectsEmptyAndUpdatesAccount() {
        viewModel.onEditProfile()
        viewModel.onNameChange("   ")
        viewModel.onSaveName()
        assertTrue(state.nameForm!!.showNameError)
        assertTrue(sentNames.isEmpty())

        viewModel.onNameChange(" Ram M ")
        viewModel.onSaveName()
        assertNull(state.nameForm)
        assertEquals(listOf("Ram M"), sentNames)
        assertEquals("Ram M", state.profile.name)
    }

    @Test
    fun rename_failureKeepsOldNameAndShowsError() {
        nameResult = Result.failure(IllegalStateException())
        viewModel.onEditProfile()
        viewModel.onNameChange("New")
        viewModel.onSaveName()
        assertNotNull(state.nameForm?.saveError)
        assertFalse(state.nameForm!!.isSaving)
        assertEquals("ram", state.profile.name)
    }

    @Test
    fun theme_changeIsSavedAndShown() {
        viewModel.onThemeChange(ThemeMode.Dark)
        assertEquals(ThemeMode.Dark, settings.themeMode.value)
        assertEquals(ThemeMode.Dark, state.themeMode)
    }

    @Test
    fun settings_staySeparatePerUser() = runBlocking {
        profiles.setDietaryPreferences(setOf(DietaryPreference.Halal))
        profiles.setNotificationsEnabled(false)
        profiles.setAvatar("content://1")
        user = "other"
        assertEquals(UserProfile("other", "other@example.com"), profiles.getProfile().first())
    }
}
