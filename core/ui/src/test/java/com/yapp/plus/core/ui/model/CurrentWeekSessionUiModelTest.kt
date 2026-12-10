package com.yapp.plus.core.ui.model

import com.yapp.plus.domain.session.model.SessionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class CurrentWeekSessionUiModelTest {
    @Test
    fun serverFlagControlsRejectedPhotoResubmissionAcrossMidnight() {
        val session =
            CurrentWeekSessionUiModel(
                "팀 세션",
                "오후 11시",
                "",
                AttendanceStatusUiModel.Rejected,
                sessionDate = LocalDate.of(2026, 11, 30),
                startTime = LocalTime.of(23, 0),
                endTime = LocalTime.of(2, 0),
                endDate = LocalDate.of(2026, 12, 1),
                type = SessionType.TEAM,
                canSubmitTeamPhoto = true,
            )
        val during = Instant.parse("2026-11-30T16:59:59Z")
        assertTrue(session.canUploadTeamPhoto(during))
        assertFalse(session.copy(canSubmitTeamPhoto = false).canUploadTeamPhoto(during))
        assertFalse(session.canUploadTeamPhoto(Instant.parse("2026-11-30T17:00:00Z")))
    }
}
