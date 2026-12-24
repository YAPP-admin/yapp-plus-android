package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamVerificationSession
import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationSessionResponse(
    val sessionId: Long,
    val title: String,
    val photos: List<TeamVerificationThumbnailResponse>,
) {
    fun toDomain(): TeamVerificationSession =
        TeamVerificationSession(sessionId, title, photos.map(TeamVerificationThumbnailResponse::toDomain))
}
