package com.ram.mealmate.data

import com.ram.mealmate.domain.MealEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.UUID

/** In-memory meal tracker; entries last until the app process ends. */
class FakeMealTrackerRepository(
    private val userKey: () -> String = ::currentUserKey,
) : MealTrackerRepository {

    private val mealsByUser = MutableStateFlow<Map<String, List<MealEntry>>>(emptyMap())

    override fun getTodayMeals(): Flow<List<MealEntry>> {
        val user = userKey()
        return mealsByUser.map { meals ->
            val today = LocalDate.now()
            meals[user].orEmpty().filter { it.date == today }
        }
    }

    override fun getBudgetLeft(): Flow<Double> =
        getTodayMeals().map { meals -> DAILY_BUDGET - meals.sumOf { it.cost } }

    override suspend fun addMeal(recipeId: String, name: String, servings: Int, cost: Double): Result<Unit> {
        val entry = MealEntry(
            id = UUID.randomUUID().toString(),
            recipeId = recipeId,
            name = name,
            servings = servings,
            cost = cost,
            date = LocalDate.now(),
        )
        val user = userKey()
        mealsByUser.update { it + (user to it[user].orEmpty() + entry) }
        return Result.success(Unit)
    }

    private companion object {
        const val DAILY_BUDGET = 350.0
    }
}
