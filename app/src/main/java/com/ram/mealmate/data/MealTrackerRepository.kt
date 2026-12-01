package com.ram.mealmate.data

import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.MealEntry
import com.ram.mealmate.domain.MealTrackerOverview
import com.ram.mealmate.domain.MealType
import kotlinx.coroutines.flow.Flow

/** The signed-in user's logged meals and meal budget. Use the shared [Repositories.mealTracker]. */
interface MealTrackerRepository {
    /** Meals, budget and everything calculated from them; emits again on every change. */
    fun getOverview(): Flow<MealTrackerOverview>

    /** Logs a meal for today. [cost] is in pesos. */
    suspend fun addMeal(
        name: String,
        type: MealType,
        cost: Double,
        calories: Int? = null,
        recipeId: String? = null,
    ): Result<Unit>

    /** Replaces the meal with the same id, or puts it back if it was deleted. */
    suspend fun saveMeal(meal: MealEntry): Result<Unit>
    suspend fun deleteMeal(id: String): Result<Unit>
    suspend fun setBudget(budget: MealBudget): Result<Unit>
}
