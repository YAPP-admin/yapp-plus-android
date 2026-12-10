package com.yapp.plus.data.attendance

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.attendance.repository.AttendanceRepository

class AttendanceRepositoryImpl(
    private val dataSource: AttendanceDataSource,
) : AttendanceRepository {
    override suspend fun fetchCurrentReport() = invokeRequestOrThrow { dataSource.fetchCurrentReport() }

    override suspend fun saveReport(
        reportId: Long?,
        types: Set<AttendanceReportType>,
        reason: String,
    ) = invokeRequestOrThrow { dataSource.saveReport(reportId, types, reason) }

    override suspend fun verifyAttendance(
        sessionId: Long,
        code: Int,
    ) = invokeRequestOrThrow { dataSource.verifyAttendance(sessionId, code) }

    override suspend fun submitReport(
        type: AttendanceReportType,
        reason: String,
    ) = invokeRequestOrThrow { dataSource.submitReport(type, reason) }
}
