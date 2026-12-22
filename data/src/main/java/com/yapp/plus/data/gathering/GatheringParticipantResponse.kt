package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringParticipantResponse(
    val name: String,
    val role: String,
    val generationNumber: Int?,
    val position: String?,
)
