package com.yapp.plus.core.ui.formatter

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private const val DIGITS_PER_GROUP = 3

val GroupedAmountVisualTransformation =
    VisualTransformation { original ->
        val grouped =
            original.text
                .reversed()
                .chunked(DIGITS_PER_GROUP)
                .joinToString(",")
                .reversed()
        val digitPositions = grouped.indices.filter { grouped[it] != ',' }
        val offsets =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    if (offset == 0) return 0
                    return digitPositions[offset - 1] + 1
                }

                override fun transformedToOriginal(offset: Int): Int {
                    val textBeforeCursor = grouped.take(offset)
                    return textBeforeCursor.count { it != ',' }
                }
            }
        TransformedText(AnnotatedString(grouped), offsets)
    }
