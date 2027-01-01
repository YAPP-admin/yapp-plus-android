package com.yapp.plus.domain.impromptu.model

import com.yapp.plus.domain.profile.model.UserPosition

data class ImpromptuParticipant(
    val name: String,
    val position: UserPosition?,
    val isHost: Boolean,
    val isMe: Boolean,
    val teamName: String?,
)
