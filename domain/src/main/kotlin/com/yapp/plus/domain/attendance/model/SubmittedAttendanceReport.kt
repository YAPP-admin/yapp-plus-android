package com.yapp.plus.domain.attendance.model

data class SubmittedAttendanceReport(
    val type: AttendanceReportType,
    val reason: String?,
)
