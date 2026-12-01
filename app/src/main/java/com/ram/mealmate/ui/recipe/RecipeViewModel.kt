package com.ram.mealmate.ui.recipe

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ram.mealmate.data.MealTrackerRepository
import com.ram.mealmate.data.RecipeCatalogRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.RecipeCategory
import com.ram.mealmate.ui.navigation.Routes
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property recipes null until the first load, so "No recipes found" doesn't flash while loading.
 * @property category null means "All".
 * @property cookAtHome only show recipes that fit in [budgetLeft], under the Cook at Home banner.
 */
data class RecipeUiState(
    val recipes: List<CatalogRecipe>? = null,
    val savedIds: Set<String> = emptySet(),
    val query: String = "",
    val category: RecipeCategory? = null,
    val cookAtHome: Boolean = false,
    val budgetLeft: Double? = null,
    @get:StringRes val loadError: Int? = null,
) {
    /** [recipes] matching the search, the chip and (in Cook at Home mode) the budget together. */
    val visibleRecipes: List<CatalogRecipe>?
        get() = recipes?.filter { recipe ->
            recipe.name.contains(query.trim(), ignoreCase = true) &&
                (category == null || category in recipe.categories) &&
                (!cookAtHome || budgetLeft == null || recipe.cost <= budgetLeft)
        }
}

class RecipeViewModel(
    savedStateHandle: SavedStateHandle,
    private val catalog: RecipeCatalogRepository = Repositories.recipeCatalog,
    tracker: MealTrackerRepository = Repositories.mealTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RecipeUiState(cookAtHome = savedStateHandle[Routes.ARG_COOK_AT_HOME] ?: false)
    )
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    init {
        observe(catalog.getRecipes()) { copy(recipes = it) }
        observe(catalog.getSavedIds()) { copy(savedIds = it) }
        observe(tracker.getOverview()) { copy(budgetLeft = it.budgetLeft) }
    }

    fun onQueryChange(value: String) = _uiState.update { it.copy(query = value) }

    fun onCategoryChange(value: RecipeCategory?) = _uiState.update { it.copy(category = value) }

    /** Leave Cook at Home mode and show every recipe again. */
    fun onExitCookAtHome() = _uiState.update { it.copy(cookAtHome = false) }

    fun onToggleSaved(recipeId: String) {
        val saved = recipeId !in _uiState.value.savedIds
        viewModelScope.launch {
            catalog.setSaved(recipeId, saved)
                .onFailure { e -> _uiState.update { it.copy(loadError = e.toUserMessage()) } }
        }
    }

    private fun <T> observe(flow: Flow<T>, reduce: RecipeUiState.(T) -> RecipeUiState) {
        viewModelScope.launch {
            flow
                .catch { e -> _uiState.update { it.copy(loadError = e.toUserMessage()) } }
                .collect { value -> _uiState.update { it.reduce(value) } }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RecipeViewModel(createSavedStateHandle()) }
        }
    }
}
