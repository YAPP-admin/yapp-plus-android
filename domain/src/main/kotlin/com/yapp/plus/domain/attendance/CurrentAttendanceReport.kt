package com.yapp.plus.domain.attendance

import java.time.Instant

data class CurrentAttendanceReport(
    val reportId: Long,
    val types: Set<AttendanceReportType>,
    val reason: String?,
    val submittedAt: Instant,
)
