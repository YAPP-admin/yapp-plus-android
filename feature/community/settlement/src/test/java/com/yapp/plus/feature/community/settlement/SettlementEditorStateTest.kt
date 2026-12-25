package com.yapp.plus.feature.community.settlement

import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.feature.community.settlement.components.formatDecimalSettlementShare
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

    @Test
    fun decimalPreviewRoundsToThreePlacesWithoutChangingCharge() {
        val state = SettlementEditorState(totalText = "10001", selected = setOf(1L, 2L))

        assertEquals("3,333.667", formatDecimalSettlementShare(10001, state.peopleCount))
        assertEquals("3333", state.amountText)
        assertEquals("50,000.500", formatDecimalSettlementShare(100001, 2))
        assertEquals("0.000", formatDecimalSettlementShare(0, 3))
    }

    @Test
    fun requestConfirmationUsesActualOverrideAndRecipientCount() {
        val state =
            SettlementEditorState(
                bank = SettlementBank.TOSS,
                number = "001234",
                holder = "정산자",
                totalText = "10001",
                selected = setOf(1L, 2L),
                amountOverride = "3000",
            )
        val draft = checkNotNull(state.draft())

        assertEquals(10001L, draft.totalAmount)
        assertEquals(3000L, draft.perPersonAmount)
        assertEquals(2, draft.recipientUserIds.size)
        assertEquals(3, state.peopleCount)
    }
}
