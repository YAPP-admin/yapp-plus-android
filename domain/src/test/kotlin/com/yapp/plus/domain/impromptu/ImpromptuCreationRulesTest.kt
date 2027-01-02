package com.yapp.plus.domain.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ImpromptuCreationRulesTest {
    private val now = Instant.parse("2027-01-01T00:00:00Z")
    private val date = LocalDate.of(2027, 1, 1)

    @Test fun acceptsTodayAndOverlappingDeadlineWhenTimeIsSpecified() {
        assertTrue(valid(time = LocalTime.of(11, 0), deadline = date.atTime(11, 0)))
        assertFalse(valid(time = LocalTime.of(11, 0), deadline = date.atTime(11, 1)))
    }

    @Test fun undecidedTimeUsesKoreanEndOfDayAndFutureDeadline() {
        assertTrue(valid(deadline = date.atTime(23, 59)))
        assertFalse(valid(deadline = date.plusDays(1).atStartOfDay()))
        assertFalse(valid(deadline = date.atTime(9, 0)))
        assertFalse(valid(deadline = date.atTime(8, 59)))
    }

    @Test fun rejectsMissingFieldsAndNonMinuteTimes() {
        assertFalse(valid(startsDate = null))
        assertFalse(valid(deadline = null))
        assertFalse(valid(capacity = null))
        assertFalse(valid(time = LocalTime.of(11, 0, 1)))
        assertFalse(valid(deadline = date.atTime(10, 0, 1)))
    }

    @Test fun checksRawTextAndCapacityBoundaries() {
        assertTrue(valid(title = "x".repeat(30), body = "y".repeat(300), capacity = 30))
        assertFalse(valid(title = "x".repeat(31)))
        assertFalse(valid(body = "y".repeat(301)))
        assertFalse(valid(title = " \n "))
        assertFalse(valid(body = " \n "))
        assertFalse(valid(capacity = 1))
        assertFalse(valid(capacity = 31))
    }

    private fun valid(
        title: String = "title",
        body: String = "body",
        startsDate: LocalDate? = date,
        time: LocalTime? = null,
        deadline: LocalDateTime? = date.atTime(10, 0),
        capacity: Int? = 2,
    ) = ImpromptuCreationRules.isValidInput(
        title = title,
        body = body,
        startsDate = startsDate,
        startsTime = time,
        deadline = deadline,
        capacity = capacity,
        now = now,
    )
}
