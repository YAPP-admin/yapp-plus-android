package com.yapp.plus.domain.profile.model

data class UserMembership(
    val status: MembershipStatus,
    val generationId: Long,
    val generationNumber: Int,
    val position: UserPosition?,
    val teamName: String? = null,
)
