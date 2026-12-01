package com.ram.mealmate.ui.foodcast

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.FoodCastRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.domain.CommunityPost
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.StreamCategory
import com.ram.mealmate.domain.UpcomingStream
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

enum class FoodCastTab { Live, Community }

/**
 * @property liveStreams null until the first load, so the empty message doesn't flash while loading.
 * @property category null means "All".
 * @property now what "time ago" is measured from; moves forward on refresh and on new posts.
 * @property scrollToNewPost the user just posted, so the feed should jump to the top once.
 */
data class FoodCastUiState(
    val tab: FoodCastTab = FoodCastTab.Live,
    val liveStreams: List<LiveStream>? = null,
    val upcoming: List<UpcomingStream>? = null,
    val reminderIds: Set<String> = emptySet(),
    val category: StreamCategory? = null,
    val posts: List<CommunityPost> = emptyList(),
    val now: Instant = Instant.now(),
    val isRefreshing: Boolean = false,
    val scrollToNewPost: Boolean = false,
    @get:StringRes val loadError: Int? = null,
) {
    val visibleLiveStreams: List<LiveStream>?
        get() = liveStreams?.filter { category == null || it.category == category }

    val visibleUpcoming: List<UpcomingStream>?
        get() = upcoming?.filter { category == null || it.category == category }
}

class FoodCastViewModel(
    private val repository: FoodCastRepository = Repositories.foodCast,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodCastUiState())
    val uiState: StateFlow<FoodCastUiState> = _uiState.asStateFlow()

    init {
        observe(repository.getLiveStreams()) { copy(liveStreams = it) }
        observe(repository.getUpcomingStreams()) { copy(upcoming = it) }
        observe(repository.getReminderIds()) { copy(reminderIds = it) }
        observe(repository.getPosts()) { withPosts(it) }
    }

    fun onTabChange(tab: FoodCastTab) = _uiState.update { it.copy(tab = tab) }

    fun onCategoryChange(value: StreamCategory?) = _uiState.update { it.copy(category = value) }

    fun onToggleReminder(streamId: String) {
        val enabled = streamId !in _uiState.value.reminderIds
        launchAction { repository.setReminder(streamId, enabled) }
    }

    fun onToggleLike(postId: String) {
        val post = _uiState.value.posts.find { it.id == postId } ?: return
        launchAction { repository.setPostLiked(postId, !post.likedByMe) }
    }

    fun onRefresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, loadError = null) }
        launchAction {
            repository.refreshPosts().also {
                _uiState.update { it.copy(isRefreshing = false, now = Instant.now()) }
            }
        }
    }

    fun onScrolledToNewPost() = _uiState.update { it.copy(scrollToNewPost = false) }

    /** A new post of the user's own brings up the Community tab, so they see it on the way back. */
    private fun FoodCastUiState.withPosts(new: List<CommunityPost>): FoodCastUiState {
        val top = new.firstOrNull()
        val topChanged = posts.isNotEmpty() && top?.id != posts.first().id
        val justPosted = topChanged && top?.isMine == true
        return copy(
            posts = new,
            now = if (topChanged) Instant.now() else now,
            tab = if (justPosted) FoodCastTab.Community else tab,
            scrollToNewPost = scrollToNewPost || justPosted,
        )
    }

    private fun launchAction(action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            action().onFailure { e -> _uiState.update { it.copy(loadError = e.toUserMessage()) } }
        }
    }

    private fun <T> observe(flow: Flow<T>, reduce: FoodCastUiState.(T) -> FoodCastUiState) {
        viewModelScope.launch {
            flow
                .catch { e -> _uiState.update { it.copy(loadError = e.toUserMessage()) } }
                .collect { value -> _uiState.update { it.reduce(value) } }
        }
    }
}
