package com.yapp.plus.domain.afterparty

import java.time.Instant
import java.time.ZoneId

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
            .atZone(ZoneId.of("Asia/Seoul"))
            .toLocalDate()
            .plusDays(1)
            .atStartOfDay(ZoneId.of("Asia/Seoul"))
            .toInstant()

    fun canShowSettlements(now: Instant): Boolean = !now.isBefore(settlementAvailableAt())

    fun canVote(now: Instant): Boolean = state == AfterpartyState.OPEN && now.isBefore(schedule.deadline)
}
