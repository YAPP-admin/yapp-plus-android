package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationFeedResponse(
    val sessionId: Long,
    val sessionTitle: String,
    val items: List<TeamVerificationPostResponse>,
) {
    fun toDomain(): TeamVerificationFeed =
        TeamVerificationFeed(sessionId, sessionTitle, items.map(TeamVerificationPostResponse::toDomain))
}
