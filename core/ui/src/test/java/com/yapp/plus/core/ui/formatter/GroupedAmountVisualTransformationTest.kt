package com.yapp.plus.core.ui.formatter

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupedAmountVisualTransformationTest {
    @Test
    fun insertsGroupSeparatorsAndPreservesCursorOffsets() {
        val result = GroupedAmountVisualTransformation.filter(AnnotatedString("1234567"))

        assertEquals("1,234,567", result.text.text)
        assertEquals(1, result.offsetMapping.originalToTransformed(1))
        assertEquals(3, result.offsetMapping.originalToTransformed(2))
        assertEquals(1, result.offsetMapping.transformedToOriginal(2))
        assertEquals(7, result.offsetMapping.transformedToOriginal(9))
    }

    @Test
    fun leavesEmptyTextAndItsCursorUnchanged() {
        val result = GroupedAmountVisualTransformation.filter(AnnotatedString(""))

        assertEquals("", result.text.text)
        assertEquals(0, result.offsetMapping.originalToTransformed(0))
        assertEquals(0, result.offsetMapping.transformedToOriginal(0))
    }
}
