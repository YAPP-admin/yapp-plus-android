package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamVerificationStatus
import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationStatusResponse(
    val teamId: Long,
    val teamName: String,
    val approved: Boolean,
    val uploaderPosition: String?,
) {
    fun toDomain(): TeamVerificationStatus =
        TeamVerificationStatus(
            teamId,
            teamName,
            approved,
            uploaderPosition.toVerificationPosition(),
        )
}
