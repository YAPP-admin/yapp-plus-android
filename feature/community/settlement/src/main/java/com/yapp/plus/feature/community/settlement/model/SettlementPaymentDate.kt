package com.yapp.plus.feature.community.settlement.model

import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PAYMENT_DATE_FORMAT = DateTimeFormatter.ofPattern("MM.dd", Locale.KOREA)

internal fun SettlementDetail.paymentDate(): String? {
    if (item.paymentStatus != SettlementPaymentStatus.PAID) return null
    return statusChangedAt?.atZone(SEOUL_ZONE)?.format(PAYMENT_DATE_FORMAT)
}
