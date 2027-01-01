package com.yapp.plus.domain.impromptu.model

data class ImpromptuParticipants(
    val participantCount: Int,
    val capacity: Int,
    val participants: List<ImpromptuParticipant>,
)
