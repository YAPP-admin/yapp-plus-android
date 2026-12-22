package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringCardResponse(
    val type: String,
    val id: Long,
    val title: String,
    val subtitle: String,
    val thumbnailReference: String,
    val recruitmentStatus: String,
    val recruitmentClosesAt: String,
    val participantCount: Int,
    val capacity: Int,
)
