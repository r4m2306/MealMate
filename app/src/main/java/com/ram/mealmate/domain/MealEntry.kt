package com.ram.mealmate.domain

import java.time.LocalDate

/** A meal logged in the meal tracker. [cost] is in Philippine pesos. */
data class MealEntry(
    val id: String,
    val recipeId: String,
    val name: String,
    val servings: Int,
    val cost: Double,
    val date: LocalDate,
)
