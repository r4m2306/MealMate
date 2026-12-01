package com.ram.mealmate.ui.screens.recipe

import androidx.annotation.StringRes
import com.ram.mealmate.R

/** Pure validation/parsing rules for the Add/Edit Recipe form. */
object RecipeValidator {
    const val MAX_TITLE_LENGTH = 80
    const val MAX_COST = 1_000_000.0

    /** Splits a multi-line text field into trimmed, non-blank lines (one ingredient / step per line). */
    fun lines(text: String): List<String> =
        text.lines().map { it.trim().removePrefix("-").removePrefix("•").trim() }.filter { it.isNotEmpty() }

    /** Parses a cost like "150", "150.50" or "150,50"; null if not a number. */
    fun parseCost(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

    @StringRes
    fun title(value: String): Int? = when {
        value.isBlank() -> R.string.error_title_required
        value.trim().length > MAX_TITLE_LENGTH -> R.string.error_title_long
        else -> null
    }

    @StringRes
    fun ingredients(text: String): Int? = if (lines(text).isEmpty()) R.string.error_ingredients_required else null

    @StringRes
    fun steps(text: String): Int? = if (lines(text).isEmpty()) R.string.error_steps_required else null

    @StringRes
    fun cost(text: String): Int? {
        val cost = parseCost(text) ?: return R.string.error_cost_invalid
        return if (cost < 0 || cost > MAX_COST || cost.isNaN()) R.string.error_cost_invalid else null
    }

    @StringRes
    fun mood(value: String): Int? = if (value.isBlank()) R.string.error_mood_required else null
}
