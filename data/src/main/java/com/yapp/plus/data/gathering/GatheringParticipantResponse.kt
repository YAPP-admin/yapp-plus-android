package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringParticipant
import com.yapp.plus.domain.profile.model.UserPosition
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringParticipantResponse(
    val name: String,
    val role: String,
    val generationNumber: Int?,
    val position: String?,
) {
    fun toDomain(): GatheringParticipant {
        require(role in setOf("LEADER", "MEMBER"))
        return GatheringParticipant(
            name,
            role == "LEADER",
            generationNumber,
            UserPosition.entries.find { it.name == position },
        )
    }
}
