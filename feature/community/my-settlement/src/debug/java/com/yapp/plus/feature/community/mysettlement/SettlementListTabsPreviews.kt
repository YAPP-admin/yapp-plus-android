package com.yapp.plus.feature.community.mysettlement

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true, widthDp = 393, name = "미송금 있음")
@Composable
private fun UnpaidSettlementTabsPreview() =
    YappTheme {
        SettlementListTabs(isReceiving = false, hasUnpaid = true, onSelect = {})
    }

@Preview(showBackground = true, widthDp = 393, name = "받을 돈 선택 중 미송금 있음")
@Composable
private fun ReceivingWithUnpaidSettlementTabsPreview() =
    YappTheme {
        SettlementListTabs(isReceiving = true, hasUnpaid = true, onSelect = {})
    }

@Preview(showBackground = true, widthDp = 393, name = "미송금 없음")
@Composable
private fun PaidSettlementTabsPreview() =
    YappTheme {
        SettlementListTabs(isReceiving = false, hasUnpaid = false, onSelect = {})
    }
