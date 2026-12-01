package com.ram.mealmate.ui.screens.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.data.RecipeRepository
import com.ram.mealmate.domain.Recipe
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

sealed interface RecipeListUiState {
    data object Loading : RecipeListUiState
    data object Empty : RecipeListUiState
    data class Success(val recipes: List<Recipe>) : RecipeListUiState
    data class Error(@StringRes val message: Int) : RecipeListUiState
}

class HomeViewModel(
    private val recipeRepository: RecipeRepository = RecipeRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
) : ViewModel() {

    /** Bumped by [retry] to restart the Firestore listener after an error. */
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<RecipeListUiState> = retryTrigger
        .flatMapLatest {
            recipeRepository.getRecipes()
                .map { recipes ->
                    if (recipes.isEmpty()) RecipeListUiState.Empty else RecipeListUiState.Success(recipes)
                }
                .onStart { emit(RecipeListUiState.Loading) }
                .catch { e -> emit(RecipeListUiState.Error(e.toUserMessage())) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeListUiState.Loading)

    /** First name from the Firebase profile, for the greeting. */
    val firstName: String? = authRepository.currentUser?.displayName
        ?.trim()?.substringBefore(' ')?.takeIf { it.isNotEmpty() }

    fun retry() = retryTrigger.update { it + 1 }

    fun logout() = authRepository.logout()
}
