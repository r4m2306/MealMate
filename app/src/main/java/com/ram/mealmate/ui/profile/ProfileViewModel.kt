package com.ram.mealmate.ui.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.data.FoodCastRepository
import com.ram.mealmate.data.MealTrackerRepository
import com.ram.mealmate.data.ProfileRepository
import com.ram.mealmate.data.RecipeCatalogRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.data.SettingsRepository
import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.CommunityPost
import com.ram.mealmate.domain.DietaryPreference
import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.ThemeMode
import com.ram.mealmate.domain.UserProfile
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProfileTab { Posts, Saved }

/** The Edit profile dialog. */
data class NameForm(
    val name: String,
    val submitAttempted: Boolean = false,
    val isSaving: Boolean = false,
    @get:StringRes val saveError: Int? = null,
) {
    val isValid: Boolean get() = name.isNotBlank()
    val showNameError: Boolean get() = submitAttempted && !isValid
}

/**
 * @property budget null until it loads.
 * @property nameForm null when the Edit profile dialog is closed.
 */
data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val posts: List<CommunityPost> = emptyList(),
    val savedRecipes: List<CatalogRecipe> = emptyList(),
    val streamsWatched: Int = 0,
    val budget: MealBudget? = null,
    val tab: ProfileTab = ProfileTab.Posts,
    val nameForm: NameForm? = null,
    val themeMode: ThemeMode = ThemeMode.System,
    @get:StringRes val error: Int? = null,
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository = Repositories.profile,
    private val catalog: RecipeCatalogRepository = Repositories.recipeCatalog,
    foodCast: FoodCastRepository = Repositories.foodCast,
    private val tracker: MealTrackerRepository = Repositories.mealTracker,
    private val authRepository: AuthRepository = AuthRepository(),
    private val settings: SettingsRepository = Repositories.settings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observe(profileRepository.getProfile()) { copy(profile = it) }
        observe(foodCast.getPosts()) { posts -> copy(posts = posts.filter { it.isMine }) }
        observe(foodCast.getWatchedStreamIds()) { copy(streamsWatched = it.size) }
        observe(settings.themeMode) { copy(themeMode = it) }
        observe(tracker.getOverview()) { copy(budget = it.budget) }
        val saved = combine(catalog.getRecipes(), catalog.getSavedIds()) { recipes, ids ->
            recipes.filter { it.id in ids }
        }
        observe(saved) { copy(savedRecipes = it) }
    }

    fun onTabChange(tab: ProfileTab) = _uiState.update { it.copy(tab = tab) }

    fun onUnsave(recipeId: String) = launchAction { catalog.setSaved(recipeId, false) }

    fun onAvatarPicked(uri: String) = launchAction { profileRepository.setAvatar(uri) }

    fun onPreferencesChange(preferences: Set<DietaryPreference>) =
        launchAction { profileRepository.setDietaryPreferences(preferences) }

    fun onNotificationsChange(enabled: Boolean) =
        launchAction { profileRepository.setNotificationsEnabled(enabled) }

    fun onThemeChange(mode: ThemeMode) = settings.setThemeMode(mode)

    /** Sets the budget of the period selected in Meal Tracker. */
    fun onBudgetChange(amount: Double) {
        val budget = _uiState.value.budget ?: return
        launchAction { tracker.setBudget(budget.withAmount(amount)) }
    }

    // --- Edit profile ---

    fun onEditProfile() = _uiState.update { it.copy(nameForm = NameForm(it.profile.name.orEmpty())) }

    fun onNameChange(value: String) = updateForm { it.copy(name = value, saveError = null) }

    fun onDismissEdit() {
        if (_uiState.value.nameForm?.isSaving != true) _uiState.update { it.copy(nameForm = null) }
    }

    fun onSaveName() {
        val current = _uiState.value.nameForm ?: return
        if (current.isSaving) return
        updateForm { it.copy(submitAttempted = true, saveError = null) }
        if (!current.isValid) return
        updateForm { it.copy(isSaving = true) }
        viewModelScope.launch {
            profileRepository.setName(current.name.trim())
                .onSuccess { _uiState.update { it.copy(nameForm = null) } }
                .onFailure { e -> updateForm { it.copy(isSaving = false, saveError = e.toUserMessage()) } }
        }
    }

    private fun updateForm(change: (NameForm) -> NameForm) =
        _uiState.update { it.copy(nameForm = it.nameForm?.let(change)) }

    fun logout() = authRepository.logout()

    private fun launchAction(action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            action()
                .onSuccess { _uiState.update { it.copy(error = null) } }
                .onFailure { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
        }
    }

    private fun <T> observe(flow: Flow<T>, reduce: ProfileUiState.(T) -> ProfileUiState) {
        viewModelScope.launch {
            flow
                .catch { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
                .collect { value -> _uiState.update { it.reduce(value) } }
        }
    }
}
