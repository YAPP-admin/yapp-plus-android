package com.yapp.plus.feature.community.settlement

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.feature.community.settlement.components.SettlementCallout
import com.yapp.plus.feature.community.settlement.components.SettlementPaymentAccount
import com.yapp.plus.feature.community.settlement.components.SettlementPaymentSummary
import com.yapp.plus.core.designsystem.R as DesignSystemR
import com.yapp.plus.feature.community.R as CommunityR

@Preview(showBackground = true)
@Composable
private fun PaymentSummaryColorsPreview() {
    YappTheme { SettlementPaymentSummary(listOf(paymentColorsPreviewDetail())) }
}

@Preview(showBackground = true)
@Composable
private fun PaymentAccountColorsPreview() {
    YappTheme { SettlementPaymentAccount(paymentColorsPreviewDetail(), onCopy = {}) }
}

@Preview(showBackground = true)
@Composable
private fun InformativeSettlementCalloutPreview() {
    YappTheme {
        SettlementCallout(
            text = stringResource(DesignSystemR.string.community_pay_guide),
            background = YappMainColor.informativeWeak,
            foreground = YappMainColor.informativeContrast,
            iconResource = CommunityR.drawable.ic_settlement_notice_informative,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NeutralSettlementCalloutPreview() {
    YappTheme { SettlementCallout(stringResource(DesignSystemR.string.community_reminder)) }
}

private fun paymentColorsPreviewDetail(): SettlementDetail =
    SettlementDetail(
        item = SettlementItem(13, 9, "정산자", false, 3, 34000, SettlementPaymentStatus.UNPAID),
        account = SettlementAccount(SettlementBank.TOSS, "000-000", "정산자"),
        totalAmount = 102000,
        perPersonAmount = 34000,
        debtorCount = 2,
        paidCount = 0,
        recipientUserIds = emptySet(),
        photos = emptyList(),
        revision = 0,
    )
