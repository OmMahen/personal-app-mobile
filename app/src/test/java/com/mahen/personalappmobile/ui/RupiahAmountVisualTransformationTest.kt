package com.mahen.personalappmobile.ui

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class RupiahAmountVisualTransformationTest {
    private val transformation = RupiahAmountVisualTransformation()

    @Test
    fun formatsAnalyzedAmountWithRupiahPrefixAndIndonesianGrouping() {
        val transformed = transformation.filter(AnnotatedString("1234567"))

        assertEquals("Rp 1.234.567", transformed.text.text)
    }

    @Test
    fun keepsShortAmountsReadable() {
        assertEquals("Rp 850", transformation.filter(AnnotatedString("850")).text.text)
    }

    @Test
    fun emptyAmountStaysEmpty() {
        assertEquals("", transformation.filter(AnnotatedString("")).text.text)
    }

    @Test
    fun negativeAmountsKeepTheirSignBeforeTheCurrency() {
        assertEquals("-Rp 1.234", transformation.filter(AnnotatedString("-1234")).text.text)
    }

    @Test
    fun cursorOffsetsRoundTripAcrossGroupingSeparators() {
        val transformed = transformation.filter(AnnotatedString("1234567"))

        for (originalOffset in 0..7) {
            val displayOffset = transformed.offsetMapping.originalToTransformed(originalOffset)
            assertEquals(
                originalOffset,
                transformed.offsetMapping.transformedToOriginal(displayOffset)
            )
        }
    }

    @Test
    fun negativeCursorOffsetsRoundTrip() {
        val transformed = transformation.filter(AnnotatedString("-1234"))

        for (originalOffset in 0..5) {
            val displayOffset = transformed.offsetMapping.originalToTransformed(originalOffset)
            assertEquals(
                originalOffset,
                transformed.offsetMapping.transformedToOriginal(displayOffset)
            )
        }
    }
}
