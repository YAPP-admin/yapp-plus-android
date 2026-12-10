package com.yapp.plus.domain.settlement.policy

import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class SettlementAmountsTest {
    @Test
    fun addsOnlyUnpaidItems() {
        val items =
            listOf(
                item(1, 20_000, SettlementPaymentStatus.UNPAID),
                item(2, 30_000, SettlementPaymentStatus.PAID),
                item(3, 40_000, null),
                item(4, 50_000, SettlementPaymentStatus.UNPAID),
            )

        assertEquals(BigInteger.valueOf(70_000), items.unpaidAmount())
    }

    @Test
    fun returnsZeroForAnEmptyList() {
        assertEquals(BigInteger.ZERO, emptyList<SettlementItem>().unpaidAmount())
    }

    @Test
    fun keepsTotalsAboveLongMaxValue() {
        val items =
            listOf(
                item(1, Long.MAX_VALUE, SettlementPaymentStatus.UNPAID),
                item(2, 1, SettlementPaymentStatus.UNPAID),
            )

        assertEquals(BigInteger.valueOf(Long.MAX_VALUE) + BigInteger.ONE, items.unpaidAmount())
    }

    private fun item(
        id: Long,
        amount: Long,
        status: SettlementPaymentStatus?,
    ): SettlementItem = SettlementItem(id, 1, "정산자", false, 2, amount, status)
}
