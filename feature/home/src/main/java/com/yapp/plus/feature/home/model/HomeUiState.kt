package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel

data class HomeUiState(
    val currentWeekSchedule: AttendanceUiState<CurrentWeekSessionUiModel> = AttendanceUiState.Loading,
    val weeklyNotices: HomeNoticeUiState = HomeNoticeUiState.Loading,
    val isRefreshing: Boolean = false,
    val teamScheduleRevision: Long = 0,
    val isTeamScheduleFresh: Boolean = false,
    val attendanceResult: HomeAttendanceResult? = null,
    val isActiveStaff: Boolean = false,
    val isStaffStatusLoading: Boolean = true,
) {
    val isLoading: Boolean
        get() =
            currentWeekSchedule == AttendanceUiState.Loading ||
                weeklyNotices == HomeNoticeUiState.Loading ||
                isStaffStatusLoading
}
