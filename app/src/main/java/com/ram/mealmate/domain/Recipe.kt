package com.ram.mealmate.domain

/**
 * A recipe owned by a single user.
 *
 * @property estimatedCost estimated total cost in the user's currency.
 * @property createdAt creation time in epoch milliseconds (set by the server; null if unknown).
 */
data class Recipe(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val estimatedCost: Double = 0.0,
    val mood: String = "",
    val createdAt: Long? = null,
)

/** Moods a recipe can be tagged with in the Add/Edit form. */
object RecipeMoods {
    val all = listOf("Comfort", "Healthy", "Quick", "Cozy", "Energizing", "Celebration")
}
