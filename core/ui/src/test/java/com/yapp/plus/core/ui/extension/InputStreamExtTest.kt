package com.yapp.plus.core.ui.extension

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputStreamExtTest {
    @Test
    fun returnsAllBytesAtTheLimit() {
        val bytes = ByteArray(DEFAULT_BUFFER_SIZE + 1) { it.toByte() }

        assertArrayEquals(bytes, bytes.inputStream().readNonEmptyBytesUpTo(bytes.size))
    }

    @Test
    fun returnsNullWhenTheStreamExceedsTheLimit() {
        val bytes = ByteArray(DEFAULT_BUFFER_SIZE + 1)

        assertNull(bytes.inputStream().readNonEmptyBytesUpTo(bytes.size - 1))
    }

    @Test
    fun returnsNullForAnEmptyStream() {
        assertNull(byteArrayOf().inputStream().readNonEmptyBytesUpTo(10))
    }
}
