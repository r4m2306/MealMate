package com.ram.mealmate.domain

import androidx.annotation.DrawableRes

/**
 * A food suggested on the Home screen.
 *
 * @property rating whole stars, 0..5.
 * @property imageRes drawable to show; null shows the grey placeholder.
 */
data class FoodItem(
    val id: String,
    val name: String,
    val rating: Int,
    val reviewCount: Int,
    @get:DrawableRes val imageRes: Int? = null,
)

/**
 * A cooking livestream that is on air right now.
 *
 * @property imageRes thumbnail drawable; null shows the grey placeholder.
 */
data class LiveStream(
    val id: String,
    val title: String,
    @get:DrawableRes val imageRes: Int? = null,
)

/** Numbers shown on the Meal Tracker & Budget card. [budgetLeft] is in Philippine pesos. */
data class MealSummary(
    val budgetLeft: Double,
    val dietScore: String,
)
