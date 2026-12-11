package com.yapp.plus.feature.community.settlement

import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.feature.community.settlement.model.paymentDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class SettlementPaymentDateTest {
    @Test
    fun showsTheSeoulDateAcrossUtcMidnightAndYearBoundaries() {
        val paid = detail(SettlementPaymentStatus.PAID, Instant.parse("2026-12-31T15:00:00Z"))
        assertEquals("01.01", paid.paymentDate())
        val beforeMidnight = paid.copy(statusChangedAt = Instant.parse("2026-12-31T14:59:59Z"))
        assertEquals("12.31", beforeMidnight.paymentDate())
    }

    @Test
    fun hidesUnknownAndUnpaidDates() {
        assertNull(detail(SettlementPaymentStatus.PAID, null).paymentDate())
        assertNull(detail(SettlementPaymentStatus.UNPAID, Instant.EPOCH).paymentDate())
    }

    private fun detail(
        status: SettlementPaymentStatus,
        timestamp: Instant?,
    ): SettlementDetail =
        SettlementDetail(
            item = SettlementItem(13, 9, "정산자", false, 3, 12000, status),
            account = SettlementAccount(SettlementBank.TOSS, "000-000", "정산자"),
            totalAmount = 36000,
            perPersonAmount = 12000,
            debtorCount = 2,
            paidCount = 0,
            recipientUserIds = emptySet(),
            photos = emptyList(),
            revision = 0,
            statusChangedAt = timestamp,
        )
}
