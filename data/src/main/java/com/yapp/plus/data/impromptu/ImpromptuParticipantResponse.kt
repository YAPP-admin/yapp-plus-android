package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuParticipant
import com.yapp.plus.domain.profile.model.UserPosition
import kotlinx.serialization.Serializable

@Serializable
internal data class ImpromptuParticipantResponse(
    val name: String,
    val position: String?,
    val isHost: Boolean,
    val isMe: Boolean,
    val teamName: String?,
) {
    fun toDomain(): ImpromptuParticipant =
        ImpromptuParticipant(
            name = name,
            position =
                position?.let { value ->
                    UserPosition.entries.find { it.name == value } ?: UserPosition.UNKNOWN
                },
            isHost = isHost,
            isMe = isMe,
            teamName = teamName,
        )
}
