package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuParticipant

data class ImpromptuMemberUi(
    val participant: ImpromptuParticipant,
    val generationNumber: Int?,
)
