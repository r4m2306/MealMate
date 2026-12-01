package com.ram.mealmate.data

import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.MealEntry
import com.ram.mealmate.domain.MealTrackerOverview
import com.ram.mealmate.domain.MealType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

/** In-memory meal tracker, starting with sample past days; changes last until the app process ends. */
class FakeMealTrackerRepository(
    private val userKey: () -> String = ::currentUserKey,
    private val today: () -> LocalDate = LocalDate::now,
) : MealTrackerRepository {

    private val samples = sampleMeals(today())
    private val mealsByUser = MutableStateFlow<Map<String, List<MealEntry>>>(emptyMap())
    private val budgetByUser = MutableStateFlow<Map<String, MealBudget>>(emptyMap())

    override fun getOverview(): Flow<MealTrackerOverview> {
        val user = userKey()
        // Checks the date regularly, so an open app moves on to the new day after midnight.
        val date = flow {
            while (true) {
                emit(today())
                delay(30_000)
            }
        }.distinctUntilChanged()
        return combine(date, mealsByUser, budgetByUser) { day, meals, budgets ->
            MealTrackerOverview(
                today = day,
                meals = (meals[user] ?: samples).sortedBy { it.loggedAt },
                budget = budgets[user] ?: MealBudget(),
            )
        }
    }

    override suspend fun addMeal(
        name: String,
        type: MealType,
        cost: Double,
        calories: Int?,
        recipeId: String?,
    ): Result<Unit> = saveMeal(
        MealEntry(
            id = UUID.randomUUID().toString(),
            name = name,
            type = type,
            cost = cost,
            date = today(),
            loggedAt = Instant.now(),
            calories = calories,
            recipeId = recipeId,
        )
    )

    override suspend fun saveMeal(meal: MealEntry): Result<Unit> =
        updateMeals { meals -> meals.filter { it.id != meal.id } + meal }

    override suspend fun deleteMeal(id: String): Result<Unit> =
        updateMeals { meals -> meals.filter { it.id != id } }

    override suspend fun setBudget(budget: MealBudget): Result<Unit> {
        val user = userKey()
        budgetByUser.update { it + (user to budget) }
        return Result.success(Unit)
    }

    private fun updateMeals(change: (List<MealEntry>) -> List<MealEntry>): Result<Unit> {
        val user = userKey()
        mealsByUser.update { it + (user to change(it[user] ?: samples)) }
        return Result.success(Unit)
    }

    companion object {
        /** The 6 days before [today], so the chart isn't empty. Nothing for today itself. */
        fun sampleMeals(today: LocalDate): List<MealEntry> {
            fun meal(daysAgo: Long, type: MealType, name: String, cost: Double, calories: Int? = null): MealEntry {
                val date = today.minusDays(daysAgo)
                return MealEntry(
                    id = "sample-$daysAgo-$type",
                    name = name,
                    type = type,
                    cost = cost,
                    date = date,
                    loggedAt = date.atTime(8 + type.ordinal, 0).toInstant(ZoneOffset.UTC),
                    calories = calories,
                )
            }
            return listOf(
                meal(6, MealType.Breakfast, "Pandesal and egg", 45.0, 320),
                meal(6, MealType.Dinner, "Chicken tinola", 95.0, 410),
                meal(5, MealType.Breakfast, "Champorado", 40.0, 350),
                meal(5, MealType.Lunch, "Pork adobo with rice", 110.0, 620),
                meal(5, MealType.Dinner, "Ginisang monggo", 60.0, 380),
                meal(4, MealType.Lunch, "Chicken inasal", 149.0, 700),
                meal(4, MealType.Snack, "Turon", 25.0, 190),
                meal(3, MealType.Breakfast, "Tapsilog", 105.0, 680),
                meal(3, MealType.Dinner, "Classic pizza", 160.0),
                meal(2, MealType.Lunch, "Pancit canton", 85.0, 540),
                meal(2, MealType.Dinner, "Sinigang na baboy", 100.0, 450),
                meal(1, MealType.Breakfast, "Arroz caldo", 55.0, 300),
                meal(1, MealType.Lunch, "Bangus with rice", 95.0, 520),
                meal(1, MealType.Snack, "Banana cue", 20.0, 210),
            )
        }
    }
}
