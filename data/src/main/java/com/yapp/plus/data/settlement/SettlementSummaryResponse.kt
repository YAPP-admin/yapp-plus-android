package com.yapp.plus.data.settlement

import com.yapp.plus.domain.settlement.model.SettlementSummary
import kotlinx.serialization.Serializable

@Serializable
internal data class SettlementSummaryResponse(
    val expectedReceivableAmount: Long,
    val perPersonAmount: Long,
    val debtorCount: Int,
    val paidCount: Int,
) {
    fun toDomain(): SettlementSummary =
        SettlementSummary(expectedReceivableAmount, perPersonAmount, debtorCount, paidCount)
}
