package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringParticipantsResponse(
    val id: Long,
    val title: String,
    val subtitle: String,
    val thumbnailReference: String,
    val participantCount: Int,
    val capacity: Int,
    val participants: List<GatheringParticipantResponse>,
)
