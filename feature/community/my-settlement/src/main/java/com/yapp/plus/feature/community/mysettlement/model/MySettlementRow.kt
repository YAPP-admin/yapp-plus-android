package com.yapp.plus.feature.community.mysettlement.model

import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.settlement.model.AfterpartySettlements
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementSummary
import com.yapp.plus.domain.settlement.policy.unpaidAmount
import java.math.BigInteger

data class MySettlementRow(
    val afterparty: AfterpartySummary,
    val settlementId: Long,
    val status: SettlementPaymentStatus?,
    val unpaidAmount: BigInteger? = null,
    val summary: SettlementSummary? = null,
)

fun AfterpartySettlements.listRows(isReceiving: Boolean): List<MySettlementRow> {
    if (isReceiving) {
        return items.filter { it.isCreator }.map { item ->
            val summary = ownerSummaries[item.id]
            val status =
                when {
                    summary == null -> null
                    summary.paidCount >= summary.debtorCount -> SettlementPaymentStatus.PAID
                    else -> SettlementPaymentStatus.UNPAID
                }
            MySettlementRow(
                afterparty = afterparty,
                settlementId = item.id,
                status = status,
                summary = summary,
            )
        }
    }

    val payable = items.filter { !it.isCreator && it.paymentStatus != null }
    val first =
        payable.firstOrNull { it.paymentStatus == SettlementPaymentStatus.UNPAID }
            ?: payable.firstOrNull()
            ?: return emptyList()
    return listOf(MySettlementRow(afterparty, first.id, first.paymentStatus, payable.unpaidAmount()))
}
