package com.yapp.plus.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Preview(name = "Home", widthDp = 393, heightDp = 692)
@Preview(name = "Tall home", widthDp = 393, heightDp = 852)
@Preview(name = "Compact home", widthDp = 320, heightDp = 560)
@Composable
private fun HomeScreenPreview() {
    val state =
        AttendanceUiState.Content(
            CurrentWeekSessionUiModel(
                name = stringResource(DesignSystemR.string.attendance_home_demo_session_name),
                startTimeLabel = stringResource(DesignSystemR.string.attendance_home_demo_session_time),
                location = stringResource(DesignSystemR.string.attendance_home_demo_session_location),
                attendanceStatus = AttendanceStatusUiModel.Available,
                sessionId = 42,
                weekStartDate = java.time.LocalDate.of(2026, 10, 18),
                sessionDate = java.time.LocalDate.of(2026, 10, 24),
                startTime = java.time.LocalTime.of(14, 0),
            ),
        )
    YappTheme(darkTheme = false, dynamicColor = false) { HomeScreen(state = state) }
}

@Preview(name = "Home loading", widthDp = 393, heightDp = 692)
@Composable
private fun HomeLoadingPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeScreen(state = AttendanceUiState.Loading, isLoading = true)
    }
}

@Preview(name = "Home pull to refresh", widthDp = 393, heightDp = 692)
@Composable
private fun HomePullToRefreshPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeScreen(HomePreviewData.state(), isRefreshing = true)
    }
}
