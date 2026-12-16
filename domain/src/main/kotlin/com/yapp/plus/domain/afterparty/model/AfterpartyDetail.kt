package com.yapp.plus.domain.afterparty.model

import com.yapp.plus.domain.time.SEOUL_ZONE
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
    fun settlementAvailableAt(): Instant =
        schedule.startsAt
            .atZone(SEOUL_ZONE)
            .toLocalDate()
            .plusDays(1)
            .atStartOfDay(SEOUL_ZONE)
            .toInstant()

    fun canShowSettlements(now: Instant): Boolean = !now.isBefore(settlementAvailableAt())

    fun canShowSettlementScreen(now: Instant): Boolean =
        settlementOpen && !now.isBefore(schedule.startsAt.plusSeconds(SETTLEMENT_SCREEN_DELAY_SECONDS))

    fun canVote(now: Instant): Boolean = state == AfterpartyState.OPEN && now.isBefore(schedule.deadline)
}

private const val SETTLEMENT_SCREEN_DELAY_SECONDS = 60L
