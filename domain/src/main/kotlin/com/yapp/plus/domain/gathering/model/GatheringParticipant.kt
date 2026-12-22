package com.yapp.plus.domain.gathering.model

import com.yapp.plus.domain.profile.model.UserPosition

data class GatheringParticipant(
    val name: String,
    val isLeader: Boolean,
    val generationNumber: Int?,
    val position: UserPosition?,
)
