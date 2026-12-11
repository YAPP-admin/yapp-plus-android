package com.yapp.plus.data.settlement

import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class SettlementDetailResponse(
    val settlementId: Long,
    val afterpartyId: Long,
    val creatorName: String,
    val isMe: Boolean,
    val totalAmount: Long,
    val perPersonAmount: Long,
    val bank: SettlementBank,
    val accountNumber: String,
    val accountHolder: String,
    val participantCount: Int,
    val debtorCount: Int,
    val paidCount: Int,
    val myAmount: Long,
    val paymentStatus: SettlementPaymentStatus?,
    val recipientUserIds: Set<Long>,
    val photos: List<SettlementPhotoResponse>,
    val revision: Long,
    val statusChangedAt: String? = null,
) {
    fun toDomain(): SettlementDetail =
        SettlementDetail(
            item =
                SettlementItem(
                    settlementId,
                    afterpartyId,
                    creatorName,
                    isMe,
                    participantCount,
                    myAmount,
                    paymentStatus,
                ),
            account = SettlementAccount(bank, accountNumber, accountHolder),
            totalAmount = totalAmount,
            perPersonAmount = perPersonAmount,
            debtorCount = debtorCount,
            paidCount = paidCount,
            recipientUserIds = recipientUserIds,
            photos = photos.map(SettlementPhotoResponse::toDomain),
            revision = revision,
            statusChangedAt = statusChangedAt?.let(Instant::parse),
        )
}
