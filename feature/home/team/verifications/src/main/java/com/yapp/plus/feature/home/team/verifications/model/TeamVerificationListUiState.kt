package com.yapp.plus.feature.home.team.verifications.model

import com.yapp.plus.domain.attendance.model.TeamVerificationProgress
import com.yapp.plus.domain.attendance.model.TeamVerificationSession

internal data class TeamVerificationListUiState(
    val progress: TeamVerificationProgress?,
    val sessions: List<TeamVerificationSession>,
)
