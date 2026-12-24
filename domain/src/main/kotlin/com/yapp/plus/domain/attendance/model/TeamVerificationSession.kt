package com.yapp.plus.domain.attendance.model

data class TeamVerificationSession(
    val sessionId: Long,
    val title: String,
    val photos: List<TeamVerificationThumbnail>,
)
