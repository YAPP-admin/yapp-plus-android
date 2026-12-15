package com.yapp.plus.feature.home.model

import com.yapp.plus.domain.attendance.model.AttendanceResultStatus

data class HomeAttendanceResult(
    val sessionId: Long,
    val status: AttendanceResultStatus,
)
