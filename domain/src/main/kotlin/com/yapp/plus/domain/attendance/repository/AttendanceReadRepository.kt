package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.AttendanceScore

interface AttendanceReadRepository {
    suspend fun fetchScore(): AttendanceScore?

    suspend fun fetchHistory(cursor: String? = null): AttendanceHistoryPage
}
