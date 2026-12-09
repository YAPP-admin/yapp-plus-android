package com.yapp.plus.feature.community.settlement

import com.yapp.plus.feature.community.settlement.model.SettlementEditorState
import org.junit.Assert.assertEquals
import org.junit.Test

class SettlementEditorStateTest {
    @Test
    fun amountStaysEmptyUntilTotalIsEntered() {
        val state = SettlementEditorState(selected = setOf(1L, 2L))

        assertEquals("", state.amountText)
        assertEquals("34000", state.copy(totalText = "102000").amountText)
        assertEquals("", state.copy(totalText = "102000").copy(totalText = "").amountText)
    }

    @Test
    fun clearingAmountDoesNotRestoreCalculatedValue() {
        val state = SettlementEditorState(totalText = "102000", selected = setOf(1L, 2L))

        assertEquals("", state.copy(amountOverride = "").amountText)
        assertEquals("35000", state.copy(amountOverride = "35000").amountText)
    }
}
