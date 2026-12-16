package com.yapp.plus.domain.afterparty.model

import java.time.Instant

data class AfterpartyDetail(
    val id: Long,
    val title: String,
    val content: String,
    val schedule: AfterpartySchedule,
    val state: AfterpartyState,
    val response: AfterpartyResponse,
    val attendingCount: Int?,
    val settlementOpen: Boolean = false,
    val hyperlink: String? = null,
) {
    fun settlementAvailableAt(): Instant = schedule.startsAt.plusSeconds(SETTLEMENT_SCREEN_DELAY_SECONDS)

    fun canShowSettlements(now: Instant): Boolean = canShowSettlementScreen(now)

    fun canShowSettlementScreen(now: Instant): Boolean = settlementOpen && !now.isBefore(settlementAvailableAt())

    fun canVote(now: Instant): Boolean = state == AfterpartyState.OPEN && now.isBefore(schedule.deadline)
}

private const val SETTLEMENT_SCREEN_DELAY_SECONDS = 60L
