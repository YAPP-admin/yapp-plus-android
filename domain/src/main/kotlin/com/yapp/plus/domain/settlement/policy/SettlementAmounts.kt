package com.yapp.plus.domain.settlement.policy

import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import java.math.BigInteger

fun Iterable<SettlementItem>.unpaidAmount(): BigInteger =
    fold(BigInteger.ZERO) { total, item ->
        if (item.paymentStatus == SettlementPaymentStatus.UNPAID) {
            total + BigInteger.valueOf(item.myAmount)
        } else {
            total
        }
    }
