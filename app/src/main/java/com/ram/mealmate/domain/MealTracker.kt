package com.ram.mealmate.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class BudgetPeriod { Daily, Weekly }

/** One budget for both periods: a day gets a seventh of [weekly]. Amounts are in Philippine pesos. */
data class MealBudget(
    val weekly: Double = DEFAULT_WEEKLY,
    val period: BudgetPeriod = BudgetPeriod.Weekly,
) {
    val daily: Double get() = weekly / DAYS_PER_WEEK

    /** The budget of the selected period. */
    val amount: Double
        get() = when (period) {
            BudgetPeriod.Daily -> daily
            BudgetPeriod.Weekly -> weekly
        }

    /** This budget with the selected period's amount changed. */
    fun withAmount(value: Double): MealBudget = copy(
        weekly = when (period) {
            BudgetPeriod.Daily -> value * DAYS_PER_WEEK
            BudgetPeriod.Weekly -> value
        }
    )

    companion object {
        const val DEFAULT_WEEKLY = 1_500.0
        const val DAYS_PER_WEEK = 7
    }
}

data class DaySpending(val date: LocalDate, val amount: Double)

/**
 * Everything the app shows about meals and budget. Home, Recipes and Meal Tracker all read this one
 * snapshot, so their numbers can't disagree.
 *
 * @property meals every logged meal, oldest first.
 */
data class MealTrackerOverview(
    val today: LocalDate,
    val meals: List<MealEntry>,
    val budget: MealBudget,
) {
    val todayMeals: List<MealEntry> = meals.filter { it.date == today }

    /** Spent so far in the selected period: today, or this week since Monday. */
    val spent: Double = when (budget.period) {
        BudgetPeriod.Daily -> today
        BudgetPeriod.Weekly -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }.let { start -> meals.filter { it.date in start..today }.sumOf { it.cost } }

    /** Negative when over budget. */
    val budgetLeft: Double get() = budget.amount - spent

    /** Null until something is logged today. */
    val dietScore: DietScore? = calculateDietScore(todayMeals, budget.daily)

    /** The last 7 days, ending today; days without meals count as zero. */
    val lastSevenDays: List<DaySpending> = (6L downTo 0L).map { daysAgo ->
        val date = today.minusDays(daysAgo)
        DaySpending(date, meals.filter { it.date == date }.sumOf { it.cost })
    }

    val averageDailySpend: Double get() = lastSevenDays.sumOf { it.amount } / lastSevenDays.size
}
