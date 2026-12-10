package com.yapp.plus.domain.settlement.model

import com.yapp.plus.domain.afterparty.model.AfterpartySummary

data class AfterpartySettlements(
    val afterparty: AfterpartySummary,
    val items: List<SettlementItem>,
    val ownerSummaries: Map<Long, SettlementSummary>,
)
