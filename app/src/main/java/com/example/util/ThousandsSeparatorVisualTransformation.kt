package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * VisualTransformation that formats numeric strings (both whole numbers and decimals)
 * with a thousands separator (default dot '.' for Indonesian Rupiah, e.g. 1000000 -> 1.000.000
 * and 12345,67 -> 12.345,67).
 *
 * Keeps cursor mapping strictly monotonic and in-bounds to prevent any
 * IndexOutOfBoundsException during user typing, cursor movement, or backspacing.
 */
class ThousandsSeparatorVisualTransformation(
    private val separator: Char = '.',
    private val decimalDisplayChar: Char = ','
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val len = originalText.length
        val decimalIdx = originalText.indexOfFirst { it == ',' || it == '.' }
        val intEnd = if (decimalIdx >= 0) decimalIdx else len

        val out = StringBuilder()
        val originalToTransformed = IntArray(len + 1)
        val transformedToOriginalList = ArrayList<Int>(len * 2 + 2)

        for (i in 0 until intEnd) {
            if (i > 0 && (intEnd - i) % 3 == 0 && originalText[i].isDigit() && originalText[i - 1].isDigit()) {
                out.append(separator)
                transformedToOriginalList.add(i)
            }
            originalToTransformed[i] = out.length
            transformedToOriginalList.add(i)
            out.append(originalText[i])
        }

        if (decimalIdx >= 0) {
            originalToTransformed[decimalIdx] = out.length
            transformedToOriginalList.add(decimalIdx)
            out.append(decimalDisplayChar)
            for (i in (decimalIdx + 1) until len) {
                originalToTransformed[i] = out.length
                transformedToOriginalList.add(i)
                out.append(originalText[i])
            }
        }

        originalToTransformed[len] = out.length
        transformedToOriginalList.add(len)

        val transformedString = out.toString()
        val transformedToOriginal = transformedToOriginalList.toIntArray()
        val transformedLen = transformedString.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, len)
                return originalToTransformed[clamped].coerceIn(0, transformedLen)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, transformedToOriginal.size - 1)
                return transformedToOriginal[clamped].coerceIn(0, len)
            }
        }

        return TransformedText(AnnotatedString(transformedString), offsetMapping)
    }
}

/**
 * Normalizes user price input allowing digits and a single comma ',' (accepts both ',' and '.' keypresses)
 * for accurate fractional price-per-unit entry.
 */
fun sanitizeDecimalPriceInput(
    raw: String,
    maxIntDigits: Int = 14,
    maxFractionDigits: Int = 6
): String {
    val input = if (raw.contains(',') && raw.contains('.') && raw.lastIndexOf(',') > raw.lastIndexOf('.')) {
        raw.replace(".", "")
    } else {
        raw
    }
    var hasDecimal = false
    var intCount = 0
    var fracCount = 0
    val sb = StringBuilder()
    for (ch in input) {
        when {
            ch.isDigit() -> {
                if (!hasDecimal) {
                    if (intCount < maxIntDigits) {
                        sb.append(ch)
                        intCount++
                    }
                } else {
                    if (fracCount < maxFractionDigits) {
                        sb.append(ch)
                        fracCount++
                    }
                }
            }
            (ch == ',' || ch == '.') && !hasDecimal -> {
                hasDecimal = true
                sb.append(',')
            }
        }
    }
    return sb.toString()
}

fun parseDecimalPriceInputOrNull(raw: String): Double? {
    val normalized = raw.trim().replace(',', '.')
    if (normalized.isEmpty() || normalized == ".") return null
    val parsed = normalized.toDoubleOrNull() ?: return null
    return parsed.takeIf { !it.isNaN() && !it.isInfinite() }
}

fun parseDecimalPriceInput(raw: String): Double {
    return (parseDecimalPriceInputOrNull(raw) ?: 0.0).coerceAtLeast(0.0)
}

fun formatDoubleToDecimalInput(
    value: Double,
    maxFractionDigits: Int = 6
): String {
    if (value <= 0.0 || value.isNaN() || value.isInfinite()) return ""
    return BigDecimal.valueOf(value)
        .setScale(maxFractionDigits, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()
        .replace('.', ',')
}

