package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringParticipants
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
) {
    fun toDomain(): GatheringParticipants {
        require(id > 0 && participantCount >= 0 && capacity >= participantCount)
        return GatheringParticipants(
            id,
            title,
            subtitle,
            thumbnailReference.imageUrl(),
            participantCount,
            capacity,
            participants.map { it.toDomain() },
        )
    }
}
