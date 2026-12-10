package com.yapp.plus.data.attendance.read

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.AttendanceScore
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository

class AttendanceReadRepositoryImpl(
    private val dataSource: AttendanceReadDataSource,
) : AttendanceReadRepository {
    override suspend fun fetchScore(): AttendanceScore? = invokeRequestOrThrow { dataSource.fetchScore()?.toDomain() }

    override suspend fun fetchHistory(cursor: String?): AttendanceHistoryPage =
        invokeRequestOrThrow { dataSource.fetchHistory(cursor).toDomain() }
}
