package com.mahen.personalappmobile.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Shows raw IDR digits as Indonesian Rupiah without changing the value kept in UI state.
 * Example: 1234567 -> Rp 1.234.567
 */
internal class RupiahAmountVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val isNegative = text.text.startsWith('-')
        val digits = text.text.filter(Char::isDigit)
        val separators = (1 until digits.length)
            .filter { index -> (digits.length - index) % 3 == 0 }
        val grouped = buildString {
            digits.forEachIndexed { index, char ->
                if (index > 0 && (digits.length - index) % 3 == 0) append('.')
                append(char)
            }
        }
        val prefix = if (isNegative) "-Rp " else "Rp "
        if (digits.isEmpty()) {
            return TransformedText(
                AnnotatedString(if (isNegative) prefix else ""),
                object : OffsetMapping {
                    override fun originalToTransformed(offset: Int): Int =
                        if (isNegative && offset > 0) prefix.length else 0

                    override fun transformedToOriginal(offset: Int): Int =
                        if (isNegative && offset > 0) 1 else 0
                }
            )
        }

        val signLength = if (isNegative) 1 else 0
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, text.length)
                if (isNegative && safeOffset == 0) return 0
                val digitOffset = (safeOffset - signLength).coerceIn(0, digits.length)
                val separatorsBefore = separators.count { it <= digitOffset }
                return prefix.length + digitOffset + separatorsBefore
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (isNegative && offset == 0) return 0
                if (offset < prefix.length) return signLength
                val localOffset = (offset - prefix.length).coerceIn(0, grouped.length)
                val separatorsBefore = separators.indices.count { separatorIndex ->
                    val rawIndex = separators[separatorIndex]
                    localOffset >= rawIndex + separatorIndex + 1
                }
                return (signLength + localOffset - separatorsBefore)
                    .coerceIn(0, text.length)
            }
        }

        return TransformedText(AnnotatedString(prefix + grouped), offsetMapping)
    }
}
