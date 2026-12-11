package com.yapp.plus.feature.community.settlement

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.feature.community.settlement.components.SettlementPayment
import java.time.Instant

@Preview(showBackground = true)
@Composable
private fun PaidSettlementDatePreview() {
    val status = SettlementPaymentStatus.PAID
    val timestamp = Instant.parse("2026-03-20T15:30:00Z")
    val detail =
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
    YappTheme {
        SettlementPayment(detail = detail, submitting = false, onPayment = {})
    }
}
