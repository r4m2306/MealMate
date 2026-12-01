package com.ram.mealmate.ui.util

import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date

/** Formats a cost in the device's local currency, e.g. "₱150.00" or "$12.50". */
fun formatCost(amount: Double): String = NumberFormat.getCurrencyInstance().format(amount)

/** Formats an epoch-millis timestamp as a medium date, e.g. "Nov 27, 2026". */
fun formatDate(epochMillis: Long): String = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epochMillis))
