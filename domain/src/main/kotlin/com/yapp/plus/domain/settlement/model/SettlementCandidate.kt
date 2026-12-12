package com.yapp.plus.domain.settlement.model

import com.yapp.plus.domain.profile.model.UserPosition

data class SettlementCandidate(
    val userId: Long,
    val name: String,
    val teamName: String?,
    val position: UserPosition?,
    val generationIds: List<Long> = emptyList(),
)
