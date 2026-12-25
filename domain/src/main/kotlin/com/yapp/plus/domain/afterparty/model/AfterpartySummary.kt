package com.yapp.plus.domain.afterparty.model

data class AfterpartySummary(
    val id: Long,
    val title: String,
    val schedule: AfterpartySchedule,
    val state: AfterpartyState,
    val respondedCount: Int,
    val settlementOpen: Boolean = false,
    val response: AfterpartyResponse? = null,
)
