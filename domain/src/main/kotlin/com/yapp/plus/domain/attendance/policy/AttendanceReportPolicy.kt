package com.yapp.plus.domain.attendance.policy

import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

object AttendanceReportPolicy {
    const val MAX_REASON_LENGTH = 30

    const val MIN_REASON_LENGTH = 2

    fun reasonLength(text: String): Int = text.codePointCount(0, text.length)

    fun truncateReason(text: String): String =
        text.substring(0, text.offsetByCodePoints(0, minOf(reasonLength(text), MAX_REASON_LENGTH)))

    fun isReasonValid(text: String): Boolean =
        reasonLength(text) in MIN_REASON_LENGTH..MAX_REASON_LENGTH &&
            text.isNotBlank() &&
            text.codePoints().noneMatch {
                it == 0 || it in 0xD800..0xDFFF
            }

    fun canSubmit(
        sessionDate: LocalDate?,
        startTime: LocalTime?,
        now: Instant,
    ): Boolean {
        if (sessionDate == null || startTime == null) return false
        val startsAt = sessionDate.atTime(startTime).atZone(SEOUL_ZONE).toInstant()
        return now.isBefore(startsAt)
    }
}
