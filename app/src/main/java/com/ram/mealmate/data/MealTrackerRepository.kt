package com.ram.mealmate.data

import com.ram.mealmate.domain.MealEntry
import kotlinx.coroutines.flow.Flow

/** The signed-in user's logged meals and what they leave of the daily budget (in pesos). */
interface MealTrackerRepository {
    fun getTodayMeals(): Flow<List<MealEntry>>
    fun getBudgetLeft(): Flow<Double>

    /** Logs a meal for today. */
    suspend fun addMeal(recipeId: String, name: String, servings: Int, cost: Double): Result<Unit>
}
