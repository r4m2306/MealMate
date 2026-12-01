package com.ram.mealmate.domain

import kotlin.math.roundToInt

enum class DietLabel { Excellent, Good, Fair, Poor }

/** @property points 0..100. */
data class DietScore(val points: Int) {
    val label: DietLabel
        get() = when {
            points >= 80 -> DietLabel.Excellent
            points >= 60 -> DietLabel.Good
            points >= 40 -> DietLabel.Fair
            else -> DietLabel.Poor
        }
}

/**
 * The Diet Score formula. Everything that affects the score is in this one function.
 *
 *   score = base + main meals + variety - over budget - extra snacks, kept within 0..100
 *
 * @param mealsToday everything logged today. Nothing logged means there is no score yet (null).
 * @param dailyBudget one day's share of the budget, whichever period the user is looking at.
 */
fun calculateDietScore(mealsToday: List<MealEntry>, dailyBudget: Double): DietScore? {
    if (mealsToday.isEmpty()) return null

    // Everyone who logs something starts here.
    val base = 30

    // +15 for each of breakfast, lunch and dinner that has at least one entry (max 45).
    val mainMealsLogged = mealsToday.map { it.type }.filter { it != MealType.Snack }.distinct().size
    val mainMealPoints = mainMealsLogged * 15

    // +5 for each different food, by name, ignoring case (max 25).
    val differentFoods = mealsToday.map { it.name.trim().lowercase() }.distinct().size
    val varietyPoints = (differentFoods * 5).coerceAtMost(25)

    // -1 for every 2% that today's spending is over the daily budget (max -30).
    val overBy = (mealsToday.sumOf { it.cost } - dailyBudget).coerceAtLeast(0.0)
    val overBudgetPenalty = when {
        overBy == 0.0 -> 0
        dailyBudget <= 0.0 -> 30
        else -> (overBy / dailyBudget * 50).coerceAtMost(30.0).roundToInt()
    }

    // The first 2 snacks are free, then -10 for each one more (max -30).
    val extraSnacks = (mealsToday.count { it.type == MealType.Snack } - 2).coerceAtLeast(0)
    val snackPenalty = (extraSnacks * 10).coerceAtMost(30)

    val points = base + mainMealPoints + varietyPoints - overBudgetPenalty - snackPenalty
    return DietScore(points.coerceIn(0, 100))
}
