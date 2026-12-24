package com.yapp.plus.feature.home.approval

import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKey

internal data class HomeTeamApprovalUiState(
    val userId: Long? = null,
    val shownResults: Map<Long, TeamAttendanceResultKey>? = null,
)
