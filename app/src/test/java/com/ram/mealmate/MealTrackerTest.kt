package com.ram.mealmate

import com.ram.mealmate.data.FakeMealTrackerRepository
import com.ram.mealmate.domain.BudgetPeriod
import com.ram.mealmate.domain.DietLabel
import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.MealEntry
import com.ram.mealmate.domain.MealTrackerOverview
import com.ram.mealmate.domain.MealType
import com.ram.mealmate.domain.calculateDietScore
import com.ram.mealmate.ui.tracker.MealValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class MealTrackerTest {

    private val today = LocalDate.of(2026, 12, 2) // a Wednesday

    private fun meal(name: String, type: MealType, cost: Double = 10.0, date: LocalDate = today) =
        MealEntry(id = "$name-$type-$date", name = name, type = type, cost = cost, date = date, loggedAt = Instant.EPOCH)

    private val threeMeals = listOf(
        meal("Eggs", MealType.Breakfast), meal("Adobo", MealType.Lunch), meal("Tinola", MealType.Dinner),
    )

    private fun points(meals: List<MealEntry>, budget: Double = 200.0) = calculateDietScore(meals, budget)?.points

    @Test
    fun score_rewardsMealsAndVariety() {
        assertNull(points(emptyList()))
        assertEquals(50, points(threeMeals.take(1)))
        assertEquals(90, points(threeMeals))
        assertEquals(80, points(threeMeals.map { it.copy(name = "Adobo") }))
        assertEquals(DietLabel.Excellent, calculateDietScore(threeMeals, 200.0)?.label)
    }

    @Test
    fun score_penalizesOverBudgetAndSnacks() {
        // 30 spent of 25 is 20% over.
        assertEquals(80, points(threeMeals, budget = 25.0))
        assertEquals(60, points(threeMeals, budget = 1.0))
        val snacks = (1..4).map { meal("Chips", MealType.Snack).copy(id = "s$it") }
        assertEquals(95, points(threeMeals + snacks.take(2)))
        assertEquals(75, points(threeMeals + snacks))
    }

    @Test
    fun overview_countsWeekFromMonday() {
        val meals = listOf(
            meal("Sunday", MealType.Lunch, 100.0, today.minusDays(3)),
            meal("Monday", MealType.Lunch, 200.0, today.minusDays(2)),
            meal("Today", MealType.Lunch, 50.0),
        )
        val weekly = MealTrackerOverview(today, meals, MealBudget(weekly = 1_400.0))
        assertEquals(1_150.0, weekly.budgetLeft, 0.001)
        assertEquals(350.0 / 7, weekly.averageDailySpend, 0.001)
        assertEquals(7, weekly.lastSevenDays.size)
        val daily = weekly.copy(budget = weekly.budget.copy(period = BudgetPeriod.Daily))
        assertEquals(150.0, daily.budgetLeft, 0.001)
    }

    @Test
    fun repository_addEditDeleteUndo() = runBlocking {
        val repository = FakeMealTrackerRepository(userKey = { "ram" }, today = { today })
        suspend fun overview() = repository.getOverview().first()
        assertTrue(overview().todayMeals.isEmpty())
        assertTrue(overview().averageDailySpend > 0)
        val before = overview().budgetLeft

        repository.addMeal("Adobo", MealType.Lunch, 80.0, calories = 400)
        assertEquals(before - 80, overview().budgetLeft, 0.001)
        assertNotNull(overview().dietScore)

        val added = overview().todayMeals.single()
        repository.saveMeal(added.copy(cost = 100.0))
        assertEquals(before - 100, overview().budgetLeft, 0.001)

        repository.deleteMeal(added.id)
        assertEquals(before, overview().budgetLeft, 0.001)
        repository.saveMeal(added)
        assertEquals(listOf(added), overview().todayMeals)
    }

    @Test
    fun repository_keepsUsersApart() = runBlocking {
        var user = "ram"
        val repository = FakeMealTrackerRepository(userKey = { user }, today = { today })
        repository.setBudget(MealBudget(weekly = 900.0))
        repository.addMeal("Adobo", MealType.Lunch, 80.0)
        user = "other"
        val other = repository.getOverview().first()
        assertEquals(MealBudget(), other.budget)
        assertTrue(other.todayMeals.isEmpty())
    }

    @Test
    fun validator_parsesAmounts() {
        assertEquals(1_500.0, MealValidator.parseAmount("1,500")!!, 0.0)
        assertEquals(1_500.5, MealValidator.parseAmount("1,500.50")!!, 0.0)
        assertEquals(150.5, MealValidator.parseAmount("150,50")!!, 0.0)
        listOf("", "abc", "-5", "NaN", "1e5", "5d", ".", "1.2.3").forEach {
            assertNull(it, MealValidator.parseAmount(it))
        }
        assertNotNull(MealValidator.name("  "))
        assertNull(MealValidator.calories(""))
        assertNotNull(MealValidator.calories("abc"))
        assertNotNull(MealValidator.budget("0"))
    }
}
