package com.yapp.plus.core.ui.pagination

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CursorPageStateTest {
    @Test
    fun retainsCursorOnFailureAndResumesAfterRetry() {
        val first = CursorPageState().success(null, "opaque+/=")
        val failure = first.copy(isLoading = true).failure()
        assertEquals("opaque+/=", failure.nextCursor)
        assertTrue(failure.canLoad)
        assertTrue(failure.hasError)
        assertTrue(failure.success("opaque+/=", null).isComplete)
    }

    @Test
    fun stopsACursorCycleWithoutTreatingTheDataAsComplete() {
        val state = CursorPageState().success(null, "A").success("A", "B").success("B", "A")
        assertNull(state.nextCursor)
        assertTrue(state.hasError)
        assertFalse(state.isComplete)
    }

    @Test
    fun overlappingPageUpdatesValuesWithoutMovingEarlierRows() {
        val first = listOf(1 to "first", 2 to "old")
        val second = listOf(2 to "updated", 3 to "new")
        assertEquals(listOf(1 to "first", 2 to "updated", 3 to "new"), mergePage(first, second) { it.first })
    }
}
