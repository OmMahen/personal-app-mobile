package com.mahen.personalappmobile.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {
    @Test
    fun idrUsesRupiahPrefixAndIndonesianThousandsSeparators() {
        assertEquals("Rp 1.234.567", formatMoney("1234567"))
    }

    @Test
    fun idrOmitsFractionalDigitsAndRoundsToWholeRupiah() {
        assertEquals("Rp 1.235", formatMoney("1234.56"))
    }

    @Test
    fun negativeIdrPlacesSignBeforeCurrency() {
        assertEquals("-Rp 1.234", formatMoney("-1234"))
    }

    @Test
    fun emptyValueDisplaysZeroRupiah() {
        assertEquals("Rp 0", formatMoney(null))
    }
}