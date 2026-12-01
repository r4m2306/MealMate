package com.ram.mealmate.ui.tracker

import androidx.annotation.StringRes
import com.ram.mealmate.R
import java.math.BigDecimal
import java.math.RoundingMode

/** Pure validation/parsing rules for the meal sheet and the budget dialog. */
object MealValidator {
    private const val MAX_AMOUNT = 1_000_000.0
    private const val MAX_CALORIES = 20_000

    private val THOUSANDS = Regex("""\d{1,3}(,\d{3})+(\.\d*)?""")
    private val PLAIN = Regex("""\d+([.,]\d*)?|[.,]\d+""")

    /** Parses "1500", "1,500.50" or "150,50" as pesos; null when it isn't a valid amount. */
    fun parseAmount(text: String): Double? {
        val value = text.trim()
        val number = when {
            THOUSANDS.matches(value) -> value.replace(",", "")
            PLAIN.matches(value) -> value.replace(',', '.')
            else -> return null
        }
        return number.toDoubleOrNull()?.takeIf { it <= MAX_AMOUNT }
    }

    @StringRes
    fun name(value: String): Int? = if (value.isBlank()) R.string.tracker_error_name else null

    @StringRes
    fun cost(text: String): Int? = if (parseAmount(text) == null) R.string.error_cost_invalid else null

    /** Optional, so empty is fine. */
    @StringRes
    fun calories(text: String): Int? {
        if (text.isBlank()) return null
        val valid = text.trim().toIntOrNull() in 0..MAX_CALORIES
        return if (valid) null else R.string.tracker_error_calories
    }

    @StringRes
    fun budget(text: String): Int? {
        val amount = parseAmount(text)
        return if (amount == null || amount <= 0.0) R.string.tracker_error_budget else null
    }
}

/** An amount as the user would type it, e.g. "1500", "214.29". */
internal fun formatAmountInput(amount: Double): String =
    BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
