package com.yapp.plus.feature.community.settlement.model

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus

internal fun SettlementDetail.paymentDate(): String? {
    if (item.paymentStatus != SettlementPaymentStatus.PAID) return null
    return statusChangedAt?.let(AppDateFormatter.seoulMonthDayDot::format)
}
