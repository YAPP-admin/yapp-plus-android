package com.yapp.plus.core.ui.formatter

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class AppDateFormatterTest {
    @Test
    fun formatsZeroPaddedMonthAndDayAcrossSeoulMidnight() {
        assertEquals(
            "01.01",
            AppDateFormatter.seoulMonthDayDot.format(Instant.parse("2026-12-31T15:00:00Z")),
        )
        assertEquals(
            "12.31",
            AppDateFormatter.seoulMonthDayDot.format(Instant.parse("2026-12-31T14:59:59Z")),
        )
    }

    @Test
    fun formatsTheDateAndWeekdayInSeoulTime() {
        val instant = Instant.parse("2026-12-09T16:05:00Z")

        assertEquals("12.10 (목) 01:05", AppDateFormatter.seoulMonthDayDotDayOfWeekTime.format(instant))
    }
}
