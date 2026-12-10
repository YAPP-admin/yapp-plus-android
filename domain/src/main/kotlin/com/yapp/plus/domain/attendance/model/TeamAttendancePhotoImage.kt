package com.yapp.plus.domain.attendance.model

import java.time.Instant

data class TeamAttendancePhotoImage(
    val url: String,
    val expiresAt: Instant,
)
