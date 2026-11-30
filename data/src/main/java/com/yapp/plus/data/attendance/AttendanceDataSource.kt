package com.yapp.plus.data.attendance

import com.yapp.plus.domain.attendance.AttendanceReportType
import com.yapp.plus.domain.attendance.CurrentAttendanceReport

interface AttendanceDataSource {
    suspend fun verifyAttendance(
        sessionId: Long,
        code: Int,
    )

    suspend fun submitReport(
        type: AttendanceReportType,
        reason: String,
    ): Long

    suspend fun fetchCurrentReport(): CurrentAttendanceReport?

    suspend fun saveReport(
        reportId: Long?,
        types: Set<AttendanceReportType>,
        reason: String,
    ): Long
}
