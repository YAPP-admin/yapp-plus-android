package com.yapp.plus.data.settlement

import com.yapp.plus.domain.settlement.model.SettlementPaymentResult
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class SettlementPaymentResponse(
    val paymentStatus: SettlementPaymentStatus,
    val statusChangedAt: String? = null,
) {
    fun toDomain(): SettlementPaymentResult =
        SettlementPaymentResult(paymentStatus, statusChangedAt?.let(Instant::parse))
}
