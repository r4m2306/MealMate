package com.ram.mealmate.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

enum class MealType {
    Breakfast, Lunch, Dinner, Snack;

    companion object {
        /** What someone logging a meal at [time] most likely ate. */
        fun forTime(time: LocalTime): MealType = when (time.hour) {
            in 4..10 -> Breakfast
            in 11..14 -> Lunch
            in 15..16 -> Snack
            else -> Dinner
        }
    }
}

/**
 * A meal logged in the meal tracker.
 *
 * @property cost in Philippine pesos.
 * @property loggedAt only orders meals, so one brought back by Undo returns to its place.
 * @property recipeId the catalog recipe it was added from, if any.
 */
data class MealEntry(
    val id: String,
    val name: String,
    val type: MealType,
    val cost: Double,
    val date: LocalDate,
    val loggedAt: Instant,
    val calories: Int? = null,
    val recipeId: String? = null,
)
