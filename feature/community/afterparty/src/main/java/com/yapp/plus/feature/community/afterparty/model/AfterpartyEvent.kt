package com.yapp.plus.feature.community.afterparty.model

internal sealed interface AfterpartyEvent {
    data class SettlementCreated(
        val recipientCount: Int,
    ) : AfterpartyEvent
}
