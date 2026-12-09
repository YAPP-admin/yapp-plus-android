package com.yapp.plus.domain.afterparty

import java.math.BigInteger

fun Iterable<SettlementItem>.unpaidAmount(): BigInteger =
    fold(BigInteger.ZERO) { total, item ->
        if (item.paymentStatus == SettlementPaymentStatus.UNPAID) {
            total + BigInteger.valueOf(item.myAmount)
        } else {
            total
        }
    }
