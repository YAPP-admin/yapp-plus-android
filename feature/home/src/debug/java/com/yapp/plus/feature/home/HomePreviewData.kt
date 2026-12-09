package com.yapp.plus.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.feature.home.model.HomeNoticeUiModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import com.yapp.plus.core.designsystem.R as DesignSystemR

internal object HomePreviewData {
    val now: LocalDateTime = LocalDateTime.of(2026, 11, 3, 12, 0)

    @Composable
    fun session(status: AttendanceStatusUiModel = AttendanceStatusUiModel.NotOpen) =
        CurrentWeekSessionUiModel(
            name = stringResource(DesignSystemR.string.home_preview_session_name),
            startTimeLabel = stringResource(DesignSystemR.string.attendance_home_demo_session_time),
            location = stringResource(DesignSystemR.string.attendance_home_demo_session_location),
            attendanceStatus = status,
            sessionId = 42,
            weekStartDate = LocalDate.of(2026, 11, 1),
            sessionDate = LocalDate.of(2026, 11, 7),
            startTime = LocalTime.of(14, 0),
        )

    @Composable
    fun state(status: AttendanceStatusUiModel = AttendanceStatusUiModel.NotOpen) =
        AttendanceUiState.Content(session(status))

    @Composable
    fun notices(): List<HomeNoticeUiModel> =
        listOf(
            HomeNoticeUiModel(
                1,
                stringResource(DesignSystemR.string.home_preview_notice_session),
                isSessionNotice = true,
            ),
            HomeNoticeUiModel(
                2,
                stringResource(DesignSystemR.string.home_preview_notice_survey),
                isSessionNotice = false,
            ),
            HomeNoticeUiModel(
                3,
                stringResource(DesignSystemR.string.home_preview_notice_staff),
                isSessionNotice = false,
            ),
        )
}
