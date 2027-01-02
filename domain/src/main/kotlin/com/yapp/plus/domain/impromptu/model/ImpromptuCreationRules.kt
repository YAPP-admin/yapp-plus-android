package com.yapp.plus.domain.impromptu.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object ImpromptuCreationRules {
    const val MAX_TITLE_LENGTH = 30
    const val MAX_BODY_LENGTH = 300
    const val MIN_CAPACITY = 2
    const val MAX_CAPACITY = 30
    const val MAX_PHOTO_BYTES = 10 * 1024 * 1024
    val timeZone: ZoneId = ZoneId.of("Asia/Seoul")

    fun isValidInput(
        title: String,
        body: String,
        startsDate: LocalDate?,
        startsTime: LocalTime?,
        deadline: LocalDateTime?,
        capacity: Int?,
        now: Instant,
        requireFutureDeadline: Boolean = true,
    ): Boolean {
        if (title.isBlank() ||
            title.length > MAX_TITLE_LENGTH ||
            body.isBlank() ||
            body.length > MAX_BODY_LENGTH
        ) {
            return false
        }
        if (startsDate == null || deadline == null || capacity == null) return false
        if (capacity !in MIN_CAPACITY..MAX_CAPACITY) return false
        if (deadline != deadline.truncatedTo(ChronoUnit.MINUTES) ||
            startsTime != startsTime?.truncatedTo(ChronoUnit.MINUTES)
        ) {
            return false
        }
        if (requireFutureDeadline && !deadline.isAfter(LocalDateTime.ofInstant(now, timeZone))) return false
        return if (startsTime == null) {
            !deadline.toLocalDate().isAfter(startsDate)
        } else {
            !deadline.isAfter(startsDate.atTime(startsTime))
        }
    }
}
