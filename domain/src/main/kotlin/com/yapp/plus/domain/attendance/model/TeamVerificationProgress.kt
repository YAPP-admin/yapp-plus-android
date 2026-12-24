package com.yapp.plus.domain.attendance.model

data class TeamVerificationProgress(
    val sessionId: Long,
    val sessionName: String,
    val approvedTeamCount: Int,
    val totalTeamCount: Int,
    val teams: List<TeamVerificationStatus>,
)
