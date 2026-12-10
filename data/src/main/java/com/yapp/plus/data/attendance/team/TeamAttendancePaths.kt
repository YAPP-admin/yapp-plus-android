package com.yapp.plus.data.attendance.team

internal object TeamAttendancePaths {
    fun members(sessionId: Long): String = "sessions/$sessionId/team-members"

    fun photos(sessionId: Long): String = "sessions/$sessionId/team-attendance-photos"

    fun photoPresign(sessionId: Long): String = "${photos(sessionId)}/presign"
}
