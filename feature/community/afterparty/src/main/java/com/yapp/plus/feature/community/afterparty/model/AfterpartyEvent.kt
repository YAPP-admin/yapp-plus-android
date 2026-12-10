package com.yapp.plus.feature.community.afterparty.model

import com.yapp.plus.domain.afterparty.model.AfterpartyResponse

internal sealed interface AfterpartyEvent {
    data class SettlementCreated(
        val recipientCount: Int,
    ) : AfterpartyEvent

    data class VoteSubmitted(
        val response: AfterpartyResponse,
    ) : AfterpartyEvent
}
