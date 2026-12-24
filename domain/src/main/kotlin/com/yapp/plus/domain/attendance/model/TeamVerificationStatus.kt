package com.yapp.plus.domain.attendance.model

import com.yapp.plus.domain.profile.model.UserPosition

data class TeamVerificationStatus(
    val teamId: Long,
    val teamName: String,
    val approved: Boolean,
    val uploaderPosition: UserPosition?,
)
