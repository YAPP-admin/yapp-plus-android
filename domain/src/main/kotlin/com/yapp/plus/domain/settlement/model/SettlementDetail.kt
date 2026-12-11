package com.yapp.plus.domain.settlement.model

import java.time.Instant

data class SettlementDetail(
    val item: SettlementItem,
    val account: SettlementAccount,
    val totalAmount: Long,
    val perPersonAmount: Long,
    val debtorCount: Int,
    val paidCount: Int,
    val recipientUserIds: Set<Long>,
    val photos: List<SettlementPhoto>,
    val revision: Long,
    val statusChangedAt: Instant? = null,
)
