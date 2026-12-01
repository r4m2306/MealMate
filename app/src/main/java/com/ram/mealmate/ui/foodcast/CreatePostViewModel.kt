package com.ram.mealmate.ui.foodcast

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.FoodCastRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreatePostUiState(
    val photoUri: String? = null,
    val caption: String = "",
    val tags: String = "",
    val isPosting: Boolean = false,
    val isPosted: Boolean = false,
    @get:StringRes val error: Int? = null,
) {
    val canPost: Boolean get() = caption.isNotBlank() && !isPosting && !isPosted
}

class CreatePostViewModel(
    private val repository: FoodCastRepository = Repositories.foodCast,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreatePostUiState())
    val uiState: StateFlow<CreatePostUiState> = _uiState.asStateFlow()

    fun onPhotoChange(uri: String?) = _uiState.update { it.copy(photoUri = uri) }

    fun onCaptionChange(value: String) = _uiState.update { it.copy(caption = value) }

    fun onTagsChange(value: String) = _uiState.update { it.copy(tags = value) }

    fun onPost() {
        val state = _uiState.value
        if (!state.canPost) return
        _uiState.update { it.copy(isPosting = true, error = null) }
        viewModelScope.launch {
            repository.createPost(state.caption.trim(), parseTags(state.tags), state.photoUri)
                .onSuccess { _uiState.update { it.copy(isPosting = false, isPosted = true) } }
                .onFailure { e -> _uiState.update { it.copy(isPosting = false, error = e.toUserMessage()) } }
        }
    }
}

/** Splits "pasta, #budget quick" into its tags, without '#', blanks or repeats. */
internal fun parseTags(input: String): List<String> =
    input.split(',', '#', ' ', '\n')
        .map { it.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .distinct()
