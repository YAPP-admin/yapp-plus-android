package com.yapp.plus.domain.afterparty

data class AfterpartySettlements(
    val afterparty: AfterpartySummary,
    val items: List<SettlementItem>,
    val ownerSummaries: Map<Long, SettlementSummary>,
)
