package com.yapp.plus.domain.settlement.model

import java.time.Instant

data class SettlementPaymentResult(
    val paymentStatus: SettlementPaymentStatus,
    val statusChangedAt: Instant?,
)
