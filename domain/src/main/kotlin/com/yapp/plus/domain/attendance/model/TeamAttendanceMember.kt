package com.yapp.plus.domain.attendance.model

import com.yapp.plus.domain.profile.model.UserPosition

data class TeamAttendanceMember(
    val membershipId: Long,
    val name: String,
    val position: UserPosition?,
)
