package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.session.model.SessionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class HomeTeamVerificationWeekTest {
    private val session =
        CurrentWeekSessionUiModel(
            name = "팀 세션",
            startTimeLabel = "오후 2시",
            location = "팀별 자율 장소",
            attendanceStatus = AttendanceStatusUiModel.NotOpen,
            weekStartDate = LocalDate.of(2026, 12, 20),
            weekEndDate = LocalDate.of(2026, 12, 26),
            sessionDate = LocalDate.of(2026, 12, 26),
            type = SessionType.TEAM,
        )

    @Test
    fun showsBeforeSessionStartsAndThroughSaturdayInKorea() {
        assertFalse(isTeamVerificationWeek(session, Instant.parse("2026-12-19T14:59:59Z")))
        assertTrue(isTeamVerificationWeek(session, Instant.parse("2026-12-19T15:00:00Z")))
        assertTrue(isTeamVerificationWeek(session, Instant.parse("2026-12-26T14:59:59Z")))
        assertFalse(isTeamVerificationWeek(session, Instant.parse("2026-12-26T15:00:00Z")))
    }

    @Test
    fun ignoresAttendanceStatusButNotSessionTypeOrWeek() {
        val now = Instant.parse("2026-12-24T05:00:00Z")
        assertTrue(isTeamVerificationWeek(session.copy(attendanceStatus = AttendanceStatusUiModel.NotEligible), now))
        assertFalse(isTeamVerificationWeek(session.copy(type = SessionType.REGULAR), now))
        assertFalse(isTeamVerificationWeek(session.copy(sessionDate = LocalDate.of(2027, 1, 2)), now))
        assertFalse(isTeamVerificationWeek(session.copy(sessionDate = LocalDate.of(2026, 12, 19)), now))
        assertFalse(isTeamVerificationWeek(null, now))
    }

    @Test
    fun hidesWhenServerDatesAreUnavailable() {
        val now = Instant.parse("2026-12-24T05:00:00Z")
        assertFalse(isTeamVerificationWeek(session.copy(weekStartDate = null), now))
        assertFalse(isTeamVerificationWeek(session.copy(weekEndDate = null), now))
        assertFalse(isTeamVerificationWeek(session.copy(sessionDate = null), now))
    }
}
