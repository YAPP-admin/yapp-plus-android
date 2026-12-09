package com.yapp.plus.domain.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YappResultTest {
    @Test
    fun returnsSuccessValue() {
        assertEquals("loaded", YappResult.Success("loaded").valueOrNull())
    }

    @Test
    fun returnsNullForFailureOfAnyErrorType() {
        val result: YappResult<String, Int> = YappResult.Failure(42)

        assertNull(result.valueOrNull())
    }

    @Test
    fun returnsNullForAnAbsentResult() {
        val result: YappResult<String, Int>? = null

        assertNull(result.valueOrNull())
    }
}
