package com.ram.mealmate.ui.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.FakeHomeRepository
import com.ram.mealmate.data.HomeRepository
import com.ram.mealmate.data.ProfileRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.domain.FoodItem
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.MealSummary
import com.ram.mealmate.ui.util.toUserMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property userName display name of the signed-in user; null shows the "Foodie" fallback.
 * @property foods null until the first load, so "No foods found" doesn't flash while loading.
 */
data class HomeUiState(
    val userName: String? = null,
    val hasUnreadNotifications: Boolean = false,
    val query: String = "",
    val foods: List<FoodItem>? = null,
    val liveStreams: List<LiveStream> = emptyList(),
    val mealSummary: MealSummary? = null,
    @get:StringRes val loadError: Int? = null,
) {
    /** [foods] whose name contains [query], ignoring case. */
    val visibleFoods: List<FoodItem>?
        get() = foods?.filter { it.name.contains(query.trim(), ignoreCase = true) }
}

class HomeViewModel(
    // Swap this default for the Firebase implementation when it's ready.
    private val homeRepository: HomeRepository = FakeHomeRepository(),
    profileRepository: ProfileRepository = Repositories.profile,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observe(profileRepository.getProfile()) { copy(userName = it.name) }
        observe(homeRepository.getSuggestedFoods()) { copy(foods = it) }
        observe(homeRepository.getLiveStreams()) { copy(liveStreams = it) }
        observe(homeRepository.getMealSummary()) { copy(mealSummary = it) }
        observe(homeRepository.hasUnreadNotifications()) { copy(hasUnreadNotifications = it) }
    }

    fun onQueryChange(value: String) = _uiState.update { it.copy(query = value) }

    fun onNotificationsOpened() {
        viewModelScope.launch {
            homeRepository.markNotificationsRead()
                .onFailure { e -> _uiState.update { it.copy(loadError = e.toUserMessage()) } }
        }
    }

    private fun <T> observe(flow: Flow<T>, reduce: HomeUiState.(T) -> HomeUiState) {
        viewModelScope.launch {
            flow
                .catch { e -> _uiState.update { it.copy(loadError = e.toUserMessage()) } }
                .collect { value -> _uiState.update { it.reduce(value) } }
        }
    }
}
