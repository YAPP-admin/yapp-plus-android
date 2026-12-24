package com.yapp.plus.domain.attendance.model

data class TeamVerificationFeed(
    val sessionId: Long,
    val sessionTitle: String,
    val items: List<TeamVerificationPost>,
)
