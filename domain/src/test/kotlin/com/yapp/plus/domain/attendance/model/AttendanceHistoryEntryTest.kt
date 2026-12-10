package com.yapp.plus.domain.attendance.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendanceHistoryEntryTest {
    @Test
    fun legacyCombinedStatusPreservesBothDetails() {
        val entry = AttendanceHistoryEntry(1, "세션", AttendanceResultStatus.LATE_AND_EARLY_LEAVE, null)
        assertEquals(listOf(AttendanceDetail.LATE, AttendanceDetail.EARLY_LEAVE), entry.details)
    }

    @Test
    fun detailedEventsKeepLegacySummaryAndAbsenceConsumersWorking() {
        val entry =
            AttendanceHistoryEntry(
                1,
                "세션",
                listOf(AttendanceDetail.UNEXCUSED_LATE_ONE_HOUR, AttendanceDetail.EARLY_LEAVE_THREE_HOUR),
                null,
            )
        assertEquals(AttendanceResultStatus.LATE_AND_EARLY_LEAVE, entry.status)
        val absence = AttendanceHistoryEntry(2, "팀 세션", listOf(AttendanceDetail.UNEXCUSED_ABSENT), null)
        assertTrue(absence.isAbsent)
        assertEquals(AttendanceResultStatus.ABSENT, absence.status)
    }
}
