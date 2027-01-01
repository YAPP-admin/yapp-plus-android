package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import kotlinx.serialization.Serializable

@Serializable
internal data class ImpromptuParticipantsResponse(
    val participantCount: Int,
    val capacity: Int,
    val participants: List<ImpromptuParticipantResponse>,
) {
    fun toDomain(): ImpromptuParticipants {
        require(participantCount >= ImpromptuApi.MIN_PARTICIPANT_COUNT)
        require(capacity in ImpromptuApi.MIN_CAPACITY..ImpromptuApi.MAX_CAPACITY)
        return ImpromptuParticipants(
            participantCount = participantCount,
            capacity = capacity,
            participants = participants.map { it.toDomain() },
        )
    }
}
