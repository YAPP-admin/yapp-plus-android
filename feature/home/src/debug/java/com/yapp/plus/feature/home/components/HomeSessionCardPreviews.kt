package com.yapp.plus.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.feature.home.model.HomeAttendanceResult

@Preview(name = "Home session card", widthDp = 361)
@Composable
private fun HomeSessionCardPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSessionCard(state = AttendanceUiState.Content(sampleSession()))
    }
}

@Preview(name = "Home session card states", widthDp = 361, heightDp = 600)
@Composable
private fun HomeSessionCardStatesPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column {
            listOf(
                AttendanceUiState.Loading,
                AttendanceUiState.Empty,
                AttendanceUiState.Inactive,
                AttendanceUiState.Inactive,
                AttendanceUiState.Error,
            ).forEach { HomeSessionCard(state = it) }
        }
    }
}

@Composable
private fun sampleSession(status: AttendanceStatusUiModel = AttendanceStatusUiModel.Available) =
    CurrentWeekSessionUiModel(
        name = stringResource(R.string.attendance_home_demo_session_name),
        startTimeLabel = stringResource(R.string.attendance_home_demo_session_time),
        location = stringResource(R.string.attendance_home_demo_session_location),
        attendanceStatus = status,
        sessionId = 42,
        weekStartDate = java.time.LocalDate.of(2026, 10, 18),
        sessionDate = java.time.LocalDate.of(2026, 10, 24),
        startTime = java.time.LocalTime.of(14, 0),
    )

@Preview(name = "Home attendance completed", widthDp = 361)
@Composable
private fun HomeAttendanceCompletedPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSessionCard(
            state =
                AttendanceUiState.Content(
                    sampleSession(AttendanceStatusUiModel.CheckedIn).copy(
                        name = stringResource(R.string.attendance_home_demo_completed_session_name),
                    ),
                ),
        )
    }
}

@Preview(name = "Home late attendance", widthDp = 361)
@Composable
private fun HomeLateAttendancePreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSessionCard(
            state = AttendanceUiState.Content(sampleSession(AttendanceStatusUiModel.CheckedIn)),
            attendanceResult = HomeAttendanceResult(42, AttendanceResultStatus.LATE),
        )
    }
}

@Preview(name = "Home absent attendance", widthDp = 361)
@Composable
private fun HomeAbsentAttendancePreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSessionCard(
            state = AttendanceUiState.Content(sampleSession(AttendanceStatusUiModel.NotOpen)),
            attendanceResult = HomeAttendanceResult(42, AttendanceResultStatus.ABSENT),
        )
    }
}

@Preview(name = "Home late session content", widthDp = 321)
@Composable
private fun HomeLateSessionContentPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            HomeSessionContent(
                session = sampleSession(AttendanceStatusUiModel.CheckedIn),
                now = java.time.LocalDateTime.of(2026, 10, 24, 14, 30),
                onAttendanceClick = {},
                attendanceResult = AttendanceResultStatus.LATE,
            )
        }
    }
}

@Preview(name = "Home attendance pending approval", widthDp = 361)
@Composable
private fun HomeAttendancePendingApprovalPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSessionCard(
            state =
                AttendanceUiState.Content(
                    sampleSession(AttendanceStatusUiModel.PendingApproval),
                ),
        )
    }
}

@Preview(name = "Home server attendance result", widthDp = 361)
@Composable
private fun HomeServerAttendanceResultPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column {
            for (status in listOf(
                AttendanceResultStatus.EARLY_LEAVE,
                AttendanceResultStatus.LATE_AND_EARLY_LEAVE,
                AttendanceResultStatus.EXCUSED_ABSENCE,
            )) {
                HomeSessionCard(
                    state =
                        AttendanceUiState.Content(
                            sampleSession(AttendanceStatusUiModel.NotOpen).copy(
                                attendanceDisplayStatus = status,
                            ),
                        ),
                )
            }
        }
    }
}
