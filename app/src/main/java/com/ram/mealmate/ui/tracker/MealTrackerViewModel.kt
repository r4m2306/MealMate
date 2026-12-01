package com.ram.mealmate.ui.tracker

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ram.mealmate.data.MealTrackerRepository
import com.ram.mealmate.data.Repositories
import com.ram.mealmate.domain.BudgetPeriod
import com.ram.mealmate.domain.MealEntry
import com.ram.mealmate.domain.MealTrackerOverview
import com.ram.mealmate.domain.MealType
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

/** The Add/Edit meal sheet. @property editing the meal being changed; null when adding. */
data class MealForm(
    val editing: MealEntry? = null,
    val name: String = "",
    val type: MealType = MealType.Breakfast,
    val cost: String = "",
    val calories: String = "",
    val submitAttempted: Boolean = false,
    val isSaving: Boolean = false,
    @get:StringRes val saveError: Int? = null,
) {
    @get:StringRes
    val nameError: Int? get() = if (submitAttempted) MealValidator.name(name) else null

    @get:StringRes
    val costError: Int? get() = if (submitAttempted) MealValidator.cost(cost) else null

    @get:StringRes
    val caloriesError: Int? get() = if (submitAttempted) MealValidator.calories(calories) else null

    val isValid: Boolean
        get() = MealValidator.name(name) == null &&
            MealValidator.cost(cost) == null &&
            MealValidator.calories(calories) == null
}

/** @property form null when the Add/Edit sheet is closed. */
data class MealTrackerUiState(
    val overview: MealTrackerOverview? = null,
    val form: MealForm? = null,
    @get:StringRes val error: Int? = null,
)

class MealTrackerViewModel(
    private val repository: MealTrackerRepository = Repositories.mealTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealTrackerUiState())
    val uiState: StateFlow<MealTrackerUiState> = _uiState.asStateFlow()

    private val _deleted = Channel<MealEntry>(Channel.BUFFERED)

    /** Meals that were just deleted, to offer Undo for, once each. */
    val deleted: Flow<MealEntry> = _deleted.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.getOverview()
                .catch { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
                .collect { overview -> _uiState.update { it.copy(overview = overview) } }
        }
    }

    // --- Budget ---

    fun onPeriodChange(period: BudgetPeriod) {
        val budget = _uiState.value.overview?.budget ?: return
        launchAction { repository.setBudget(budget.copy(period = period)) }
    }

    /** Sets the selected period's budget. */
    fun onBudgetChange(amount: Double) {
        val budget = _uiState.value.overview?.budget ?: return
        launchAction { repository.setBudget(budget.withAmount(amount)) }
    }

    // --- Add / edit ---

    fun onAddClick() =
        _uiState.update { it.copy(form = MealForm(type = MealType.forTime(LocalTime.now()))) }

    fun onMealClick(meal: MealEntry) = _uiState.update {
        it.copy(
            form = MealForm(
                editing = meal,
                name = meal.name,
                type = meal.type,
                cost = formatAmountInput(meal.cost),
                calories = meal.calories?.toString().orEmpty(),
            )
        )
    }

    fun onFormChange(change: (MealForm) -> MealForm) =
        _uiState.update { it.copy(form = it.form?.let(change)) }

    fun onDismissForm() = _uiState.update { it.copy(form = null) }

    fun onSave() {
        onFormChange { it.copy(submitAttempted = true, saveError = null) }
        val form = _uiState.value.form ?: return
        val cost = MealValidator.parseAmount(form.cost)
        if (!form.isValid || form.isSaving || cost == null) return

        onFormChange { it.copy(isSaving = true) }
        val name = form.name.trim()
        val calories = form.calories.trim().toIntOrNull()
        viewModelScope.launch {
            val result = if (form.editing == null) {
                repository.addMeal(name, form.type, cost, calories)
            } else {
                repository.saveMeal(form.editing.copy(name = name, type = form.type, cost = cost, calories = calories))
            }
            result
                .onSuccess { onDismissForm() }
                .onFailure { e -> onFormChange { it.copy(isSaving = false, saveError = e.toUserMessage()) } }
        }
    }

    // --- Delete / undo ---

    fun onDelete(meal: MealEntry) = launchAction {
        repository.deleteMeal(meal.id).onSuccess { _deleted.send(meal) }
    }

    fun onUndoDelete(meal: MealEntry) = launchAction { repository.saveMeal(meal) }

    private fun launchAction(action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            action()
                .onSuccess { _uiState.update { it.copy(error = null) } }
                .onFailure { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
        }
    }
}
