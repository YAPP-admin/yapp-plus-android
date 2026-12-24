package com.yapp.plus.domain.attendance.model

data class TeamAttendanceResultKey(
    val sessionId: Long,
    val photoId: Long?,
    val kind: TeamAttendanceResultKind,
)
