package com.rentone.app.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun formatMoney(amount: Double, currencyCode: String, locale: Locale = Locale.getDefault()): String {
    return try {
        val format = NumberFormat.getCurrencyInstance(locale)
        format.currency = Currency.getInstance(currencyCode)
        format.format(amount)
    } catch (_: Exception) {
        "$amount $currencyCode"
    }
}

fun formatDate(timestamp: Long, locale: Locale = Locale.getDefault()): String {
    val cal = java.util.Calendar.getInstance(locale).apply { timeInMillis = timestamp }
    return "${cal.get(java.util.Calendar.DAY_OF_MONTH)}/${cal.get(java.util.Calendar.MONTH) + 1}/${cal.get(java.util.Calendar.YEAR)}"
}
