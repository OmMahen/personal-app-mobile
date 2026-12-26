package com.mahen.personalappmobile.ui

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

private val indonesiaLocale = Locale.forLanguageTag("id-ID")

internal fun formatMoney(value: String?, currencyCode: String = "IDR"): String {
    val amount = value?.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val normalizedCode = currencyCode.uppercase(Locale.ROOT)

    if (normalizedCode == "IDR") {
        val numberFormat = NumberFormat.getIntegerInstance(indonesiaLocale).apply {
            isGroupingUsed = true
            minimumFractionDigits = 0
            maximumFractionDigits = 0
            roundingMode = RoundingMode.HALF_UP
        }
        val sign = if (amount.signum() < 0) "-" else ""
        return "$sign" + "Rp " + numberFormat.format(amount.abs())
    }

    return try {
        NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
            currency = Currency.getInstance(normalizedCode)
            maximumFractionDigits = 2
        }.format(amount)
    } catch (_: IllegalArgumentException) {
        normalizedCode + " " + NumberFormat.getNumberInstance(indonesiaLocale).format(amount)
    }
}