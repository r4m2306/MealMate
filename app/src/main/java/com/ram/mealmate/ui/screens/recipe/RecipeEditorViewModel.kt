package com.ram.mealmate.ui.screens.recipe

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ram.mealmate.R
import com.ram.mealmate.data.RecipeRepository
import com.ram.mealmate.domain.Recipe
import com.ram.mealmate.ui.navigation.Routes
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class RecipeEditorUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    @get:StringRes val loadError: Int? = null,
    val title: String = "",
    val ingredients: String = "",
    val steps: String = "",
    val cost: String = "",
    val mood: String = "",
    val titleTouched: Boolean = false,
    val ingredientsTouched: Boolean = false,
    val stepsTouched: Boolean = false,
    val costTouched: Boolean = false,
    val submitAttempted: Boolean = false,
    val isSaving: Boolean = false,
    @get:StringRes val saveError: Int? = null,
    val saved: Boolean = false,
) {
    @get:StringRes
    val titleError: Int? get() = if (titleTouched || submitAttempted) RecipeValidator.title(title) else null

    @get:StringRes
    val ingredientsError: Int?
        get() = if (ingredientsTouched || submitAttempted) RecipeValidator.ingredients(ingredients) else null

    @get:StringRes
    val stepsError: Int? get() = if (stepsTouched || submitAttempted) RecipeValidator.steps(steps) else null

    @get:StringRes
    val costError: Int? get() = if (costTouched || submitAttempted) RecipeValidator.cost(cost) else null

    // Mood is picked from chips, so its error only shows after a save attempt.
    @get:StringRes
    val moodError: Int? get() = if (submitAttempted) RecipeValidator.mood(mood) else null

    val isValid: Boolean
        get() = RecipeValidator.title(title) == null &&
            RecipeValidator.ingredients(ingredients) == null &&
            RecipeValidator.steps(steps) == null &&
            RecipeValidator.cost(cost) == null &&
            RecipeValidator.mood(mood) == null
}

/** Backs the Add Recipe (no id) and Edit Recipe (with id) form. */
class RecipeEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RecipeRepository = RecipeRepository(),
) : ViewModel() {

    private val recipeId: String? = savedStateHandle.get<String>(Routes.ARG_RECIPE_ID)?.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(RecipeEditorUiState(isEditing = recipeId != null))
    val uiState: StateFlow<RecipeEditorUiState> = _uiState.asStateFlow()

    init {
        if (recipeId != null) load(recipeId)
    }

    private fun load(id: String) {
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            runCatching { repository.observeRecipe(id).first() }
                .onSuccess { recipe ->
                    _uiState.update {
                        if (recipe == null) {
                            it.copy(isLoading = false, loadError = R.string.error_recipe_not_found)
                        } else {
                            it.copy(
                                isLoading = false,
                                title = recipe.title,
                                ingredients = recipe.ingredients.joinToString("\n"),
                                steps = recipe.steps.joinToString("\n"),
                                cost = BigDecimal.valueOf(recipe.estimatedCost).stripTrailingZeros().toPlainString(),
                                mood = recipe.mood,
                            )
                        }
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, loadError = e.toUserMessage()) } }
        }
    }

    fun retryLoad() = recipeId?.let(::load)

    fun onTitleChange(v: String) = _uiState.update { it.copy(title = v, titleTouched = true, saveError = null) }
    fun onIngredientsChange(v: String) =
        _uiState.update { it.copy(ingredients = v, ingredientsTouched = true, saveError = null) }
    fun onStepsChange(v: String) = _uiState.update { it.copy(steps = v, stepsTouched = true, saveError = null) }
    fun onCostChange(v: String) = _uiState.update { it.copy(cost = v, costTouched = true, saveError = null) }
    fun onMoodSelect(v: String) = _uiState.update { it.copy(mood = v, saveError = null) }

    fun save() {
        _uiState.update { it.copy(submitAttempted = true, saveError = null) }
        val s = _uiState.value
        if (!s.isValid || s.isSaving || s.isLoading) return

        val recipe = Recipe(
            id = recipeId.orEmpty(),
            title = s.title.trim(),
            ingredients = RecipeValidator.lines(s.ingredients),
            steps = RecipeValidator.lines(s.steps),
            estimatedCost = RecipeValidator.parseCost(s.cost) ?: 0.0,
            mood = s.mood,
        )
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = if (recipeId == null) {
                repository.createRecipe(recipe).map { }
            } else {
                repository.updateRecipe(recipe)
            }
            result
                .onSuccess { _uiState.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, saveError = e.toUserMessage()) } }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RecipeEditorViewModel(createSavedStateHandle()) }
        }
    }
}
