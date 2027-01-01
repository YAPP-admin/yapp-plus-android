package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import kotlinx.serialization.Serializable

private const val MIN_CAPACITY = 2
private const val MAX_CAPACITY = 30

@Serializable
internal data class ImpromptuParticipantsResponse(
    val participantCount: Int,
    val capacity: Int,
    val participants: List<ImpromptuParticipantResponse>,
) {
    fun toDomain(): ImpromptuParticipants {
        require(participantCount >= 0 && capacity in MIN_CAPACITY..MAX_CAPACITY)
        return ImpromptuParticipants(
            participantCount = participantCount,
            capacity = capacity,
            participants = participants.map { it.toDomain() },
        )
    }
}
