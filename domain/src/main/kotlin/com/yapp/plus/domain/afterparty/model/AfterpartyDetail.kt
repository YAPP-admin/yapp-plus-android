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
) {
    fun settlementAvailableAt(): Instant =
        schedule.startsAt
            .atZone(SEOUL_ZONE)
            .toLocalDate()
            .plusDays(1)
            .atStartOfDay(SEOUL_ZONE)
            .toInstant()

    fun canShowSettlements(now: Instant): Boolean = !now.isBefore(settlementAvailableAt())

    fun canVote(now: Instant): Boolean = state == AfterpartyState.OPEN && now.isBefore(schedule.deadline)
}
