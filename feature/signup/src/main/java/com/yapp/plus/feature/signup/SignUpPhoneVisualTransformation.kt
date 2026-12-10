package com.yapp.plus.feature.signup

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private const val MOBILE_PREFIX = "01"
private const val STANDARD_MOBILE_PREFIX = "010"
private const val MIN_FORMATTABLE_LENGTH = 4
private const val MAX_MOBILE_LENGTH = 11
private const val LEGACY_MOBILE_LENGTH = 10
private const val MOBILE_PREFIX_LENGTH = 3
private const val LEGACY_MIDDLE_END = 6
private const val STANDARD_MIDDLE_END = 7

internal object SignUpPhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val number = text.text
        if (
            !number.startsWith(MOBILE_PREFIX) ||
            number.length !in MIN_FORMATTABLE_LENGTH..MAX_MOBILE_LENGTH ||
            number.any { it !in '0'..'9' }
        ) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val isLegacyMobileNumber =
            number.length == LEGACY_MOBILE_LENGTH && !number.startsWith(STANDARD_MOBILE_PREFIX)
        val middleEnd = if (isLegacyMobileNumber) LEGACY_MIDDLE_END else STANDARD_MIDDLE_END
        val separators = listOf(MOBILE_PREFIX_LENGTH, middleEnd).filter { it < number.length }
        val formatted =
            buildString {
                for ((index, digit) in number.withIndex()) {
                    if (index in separators) append('-')
                    append(digit)
                }
            }
        val offsetMapping =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    val inserted = separators.count { it <= offset }
                    return offset + inserted
                }

                override fun transformedToOriginal(offset: Int): Int {
                    val inserted = separators.withIndex().count { (index, position) -> position + index < offset }
                    return offset - inserted
                }
            }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
