package com.yapp.plus.domain.attendance.model

enum class TeamAttendanceResultKind {
    COMPLETED,
    ABSENT,
    REJECTED,
}

data class TeamAttendanceResultKey(
    val sessionId: Long,
    val photoId: Long?,
    val kind: TeamAttendanceResultKind,
)
