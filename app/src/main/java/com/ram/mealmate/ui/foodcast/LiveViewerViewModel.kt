package com.ram.mealmate.ui.foodcast

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ram.mealmate.data.FoodCastRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.domain.ChatMessage
import com.ram.mealmate.domain.LiveStream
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
 * @property isLoaded true once the streams are known; a null [stream] then means it isn't on air.
 * @property messages newest first.
 */
data class LiveViewerUiState(
    val stream: LiveStream? = null,
    val isLoaded: Boolean = false,
    val followedHosts: Set<String> = emptySet(),
    val messages: List<ChatMessage> = emptyList(),
    @get:StringRes val error: Int? = null,
) {
    val isFollowing: Boolean get() = stream != null && stream.hostName in followedHosts
}

class LiveViewerViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: FoodCastRepository = Repositories.foodCast,
) : ViewModel() {

    private val streamId: String = checkNotNull(savedStateHandle[Routes.ARG_STREAM_ID])

    private val _uiState = MutableStateFlow(LiveViewerUiState())
    val uiState: StateFlow<LiveViewerUiState> = _uiState.asStateFlow()

    /**
     * Compose state rather than part of [uiState]: chat updates and the flow's delay could hand the
     * text field an outdated value while typing, which doubles or drops letters.
     */
    var draft by mutableStateOf("")
        private set

    init {
        observe(repository.getLiveStreams()) { streams ->
            copy(stream = streams.find { it.id == streamId }, isLoaded = true)
        }
        launchAction { repository.markWatched(streamId) }
        observe(repository.getFollowedHosts()) { copy(followedHosts = it) }
        observe(repository.getChatMessages(streamId)) { message ->
            copy(messages = (listOf(message) + messages).take(MAX_MESSAGES))
        }
    }

    fun onDraftChange(value: String) {
        draft = value
    }

    fun onSend() {
        val text = draft.trim()
        if (text.isEmpty()) return
        draft = ""
        _uiState.update { it.copy(error = null) }
        launchAction { repository.sendChatMessage(streamId, text) }
    }

    fun onToggleFollow() {
        val state = _uiState.value
        val host = state.stream?.hostName ?: return
        launchAction { repository.setFollowing(host, !state.isFollowing) }
    }

    private fun launchAction(action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            action().onFailure { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
        }
    }

    private fun <T> observe(flow: Flow<T>, reduce: LiveViewerUiState.(T) -> LiveViewerUiState) {
        viewModelScope.launch {
            flow
                .catch { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
                .collect { value -> _uiState.update { it.reduce(value) } }
        }
    }

    companion object {
        /** Chat never stops, so old messages are dropped. */
        private const val MAX_MESSAGES = 200

        val Factory = viewModelFactory {
            initializer { LiveViewerViewModel(createSavedStateHandle()) }
        }
    }
}
