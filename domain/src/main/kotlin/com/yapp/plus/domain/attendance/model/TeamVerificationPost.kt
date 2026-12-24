package com.yapp.plus.domain.attendance.model

import com.yapp.plus.domain.profile.model.UserPosition

data class TeamVerificationPost(
    val photoId: Long,
    val teamId: Long,
    val teamName: String,
    val uploaderName: String?,
    val uploaderPosition: UserPosition?,
    val uploadedTime: String,
    val attendedCount: Int,
    val teamMemberCount: Int,
    val image: TeamAttendancePhotoImage?,
)
