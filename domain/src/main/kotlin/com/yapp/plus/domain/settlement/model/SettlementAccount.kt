package com.yapp.plus.domain.settlement.model

data class SettlementAccount(
    val bank: SettlementBank,
    val number: String,
    val holder: String,
)
