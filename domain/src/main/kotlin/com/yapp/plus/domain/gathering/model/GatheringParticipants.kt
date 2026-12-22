package com.yapp.plus.domain.gathering.model

data class GatheringParticipants(
    val id: Long,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val participantCount: Int,
    val capacity: Int,
    val participants: List<GatheringParticipant>,
)
