package com.ram.mealmate.ui.screens.recipe

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ram.mealmate.data.RecipeRepository
import com.ram.mealmate.domain.Recipe
import com.ram.mealmate.ui.navigation.Routes
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipeDetailUiState(
    val isLoading: Boolean = true,
    val recipe: Recipe? = null,
    val notFound: Boolean = false,
    @get:StringRes val loadError: Int? = null,
    val showDeleteConfirm: Boolean = false,
    val isDeleting: Boolean = false,
    @get:StringRes val deleteError: Int? = null,
    val deleted: Boolean = false,
)

class RecipeDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RecipeRepository = RecipeRepository(),
) : ViewModel() {

    private val recipeId: String = checkNotNull(savedStateHandle[Routes.ARG_RECIPE_ID])

    private val _uiState = MutableStateFlow(RecipeDetailUiState())
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    /** Live-updates the recipe, so edits made on the Edit screen show up here immediately. */
    private fun observe() {
        observeJob?.cancel()
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        observeJob = viewModelScope.launch {
            repository.observeRecipe(recipeId)
                .catch { e -> _uiState.update { it.copy(isLoading = false, loadError = e.toUserMessage()) } }
                .collect { recipe ->
                    _uiState.update { s ->
                        // Once a delete starts the document disappears; keep showing the old content.
                        if (s.isDeleting || s.deleted) s
                        else s.copy(isLoading = false, recipe = recipe, notFound = recipe == null, loadError = null)
                    }
                }
        }
    }

    fun retry() = observe()

    fun onDeleteClick() = _uiState.update { it.copy(showDeleteConfirm = true, deleteError = null) }

    fun onDismissDelete() = _uiState.update { it.copy(showDeleteConfirm = false) }

    fun confirmDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(showDeleteConfirm = false, isDeleting = true, deleteError = null) }
        viewModelScope.launch {
            repository.deleteRecipe(recipeId)
                .onSuccess { _uiState.update { it.copy(isDeleting = false, deleted = true) } }
                .onFailure { e -> _uiState.update { it.copy(isDeleting = false, deleteError = e.toUserMessage()) } }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RecipeDetailViewModel(createSavedStateHandle()) }
        }
    }
}
