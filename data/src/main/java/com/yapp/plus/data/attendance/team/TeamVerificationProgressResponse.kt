package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamVerificationProgress
import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationProgressResponse(
    val sessionId: Long,
    val sessionName: String,
    val approvedTeamCount: Int,
    val totalTeamCount: Int,
    val teams: List<TeamVerificationStatusResponse>,
) {
    fun toDomain(): TeamVerificationProgress =
        TeamVerificationProgress(
            sessionId,
            sessionName,
            approvedTeamCount,
            totalTeamCount,
            teams.map(TeamVerificationStatusResponse::toDomain),
        )
}
