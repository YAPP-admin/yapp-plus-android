package com.yapp.plus.domain.attendance.model

data class TeamVerificationThumbnail(
    val photoId: Long,
    val teamId: Long,
    val teamName: String,
    val image: TeamAttendancePhotoImage?,
)
