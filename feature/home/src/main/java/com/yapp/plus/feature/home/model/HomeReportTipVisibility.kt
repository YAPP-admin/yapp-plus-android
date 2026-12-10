package com.yapp.plus.feature.home.model

import com.yapp.plus.domain.attendance.policy.AttendanceReportPolicy
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

private val reportTipStartTime = LocalTime.of(9, 0)

internal fun shouldShowReportTip(
    sessionDate: LocalDate?,
    sessionStartTime: LocalTime?,
    now: Instant,
): Boolean {
    val date = sessionDate ?: return false
    if (!AttendanceReportPolicy.canSubmit(date, sessionStartTime, now)) return false

    val reportTipStartsAt =
        date
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atTime(reportTipStartTime)
            .atZone(SEOUL_ZONE)
            .toInstant()
    return !now.isBefore(reportTipStartsAt)
}
