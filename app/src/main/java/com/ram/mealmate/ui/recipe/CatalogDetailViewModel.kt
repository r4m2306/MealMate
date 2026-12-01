package com.ram.mealmate.ui.recipe

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ram.mealmate.R
import com.ram.mealmate.data.MealTrackerRepository
import com.ram.mealmate.data.RecipeCatalogRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.Ingredient
import com.ram.mealmate.domain.MealType
import com.ram.mealmate.domain.RecipeCategory
import com.ram.mealmate.ui.navigation.Routes
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

/**
 * @property servings chosen on the stepper; null until the recipe loads.
 * @property checkedIngredients indices of the ticked-off ingredients.
 */
data class CatalogDetailUiState(
    val isLoading: Boolean = true,
    val recipe: CatalogRecipe? = null,
    @get:StringRes val loadError: Int? = null,
    val isSaved: Boolean = false,
    val servings: Int? = null,
    val checkedIngredients: Set<Int> = emptySet(),
    val isAddingMeal: Boolean = false,
) {
    private val scale: Double
        get() = if (recipe == null || servings == null) 1.0 else servings.toDouble() / recipe.servings

    val cost: Double get() = (recipe?.cost ?: 0.0) * scale

    val ingredients: List<Ingredient>
        get() = recipe?.ingredients.orEmpty().map { it.copy(quantity = it.quantity?.times(scale)) }
}

/** Backs both the detail screen and the step-by-step cooking mode of one catalog recipe. */
class CatalogDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val catalog: RecipeCatalogRepository = Repositories.recipeCatalog,
    private val tracker: MealTrackerRepository = Repositories.mealTracker,
) : ViewModel() {

    private val recipeId: String = checkNotNull(savedStateHandle[Routes.ARG_RECIPE_ID])

    private val _uiState = MutableStateFlow(CatalogDetailUiState())
    val uiState: StateFlow<CatalogDetailUiState> = _uiState.asStateFlow()

    private val _messages = Channel<Int>(Channel.BUFFERED)

    /** String resources to show in a snackbar, once each. */
    val messages: Flow<Int> = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            catalog.observeRecipe(recipeId)
                .catch { e -> _uiState.update { it.copy(isLoading = false, loadError = e.toUserMessage()) } }
                .collect { recipe ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            recipe = recipe,
                            servings = it.servings ?: recipe?.servings,
                            loadError = if (recipe == null) R.string.error_recipe_not_found else null,
                        )
                    }
                }
        }
        viewModelScope.launch {
            catalog.getSavedIds()
                .catch { e -> _messages.send(e.toUserMessage()) }
                .collect { ids -> _uiState.update { it.copy(isSaved = recipeId in ids) } }
        }
    }

    fun onToggleSaved() {
        val saved = !_uiState.value.isSaved
        viewModelScope.launch {
            catalog.setSaved(recipeId, saved).onFailure { e -> _messages.send(e.toUserMessage()) }
        }
    }

    fun onServingsChange(value: Int) =
        _uiState.update { it.copy(servings = value.coerceIn(MIN_SERVINGS, MAX_SERVINGS)) }

    fun onToggleIngredient(index: Int) = _uiState.update {
        val checked = it.checkedIngredients
        it.copy(checkedIngredients = if (index in checked) checked - index else checked + index)
    }

    /** Logs the recipe, at the chosen servings and cost, as a meal for today. */
    fun onAddToTracker() {
        val state = _uiState.value
        val recipe = state.recipe ?: return
        if (state.isAddingMeal) return
        _uiState.update { it.copy(isAddingMeal = true) }
        viewModelScope.launch {
            tracker.addMeal(
                name = recipe.name,
                type = mealTypeFor(recipe, LocalTime.now()),
                cost = state.cost,
                recipeId = recipe.id,
            )
                .onSuccess { _messages.send(R.string.recipe_added_to_tracker) }
                .onFailure { e -> _messages.send(e.toUserMessage()) }
            _uiState.update { it.copy(isAddingMeal = false) }
        }
    }

    /** The meal it's time for, unless the recipe is only meant for other meals. */
    private fun mealTypeFor(recipe: CatalogRecipe, time: LocalTime): MealType {
        val suitable = recipe.categories.mapNotNull { category ->
            when (category) {
                RecipeCategory.Breakfast -> MealType.Breakfast
                RecipeCategory.Lunch -> MealType.Lunch
                RecipeCategory.Dinner -> MealType.Dinner
                RecipeCategory.BudgetFriendly, RecipeCategory.Healthy -> null
            }
        }
        val byTime = MealType.forTime(time)
        return if (suitable.isEmpty() || byTime in suitable) byTime else suitable.first()
    }

    companion object {
        const val MIN_SERVINGS = 1
        const val MAX_SERVINGS = 20

        val Factory = viewModelFactory {
            initializer { CatalogDetailViewModel(createSavedStateHandle()) }
        }
    }
}
