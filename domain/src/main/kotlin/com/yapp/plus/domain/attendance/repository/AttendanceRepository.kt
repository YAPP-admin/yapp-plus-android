package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.attendance.model.CurrentAttendanceReport

interface AttendanceRepository {
    suspend fun verifyAttendance(
        sessionId: Long,
        code: Int,
    )

    suspend fun submitReport(
        type: AttendanceReportType,
        reason: String,
    ): Long

    suspend fun fetchCurrentReport(): CurrentAttendanceReport? =
        throw UnsupportedOperationException("Attendance report lookup is not supported")

    suspend fun saveReport(
        reportId: Long?,
        types: Set<AttendanceReportType>,
        reason: String,
    ): Long = throw UnsupportedOperationException("Attendance report replacement is not supported")
}
