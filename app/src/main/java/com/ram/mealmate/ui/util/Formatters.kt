package com.ram.mealmate.ui.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

/** Formats a cost in the device's local currency, e.g. "₱150.00" or "$12.50". */
fun formatCost(amount: Double): String = NumberFormat.getCurrencyInstance().format(amount)

/** Formats an epoch-millis timestamp as a medium date, e.g. "Nov 27, 2026". */
fun formatDate(epochMillis: Long): String = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epochMillis))

/** Formats a Philippine peso amount regardless of device locale, e.g. "₱ 1,350.00". */
fun formatPeso(amount: Double): String = String.format(Locale.US, "₱\u00A0%,.2f", amount)

/** Formats an ingredient amount with at most 2 decimals and no trailing zeros, e.g. "1.5", "400". */
fun formatQuantity(quantity: Double): String =
    BigDecimal.valueOf(quantity).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
