package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKey

interface TeamAttendanceResultHistoryRepository {
    suspend fun fetchShown(userId: Long): Map<Long, TeamAttendanceResultKey>

    suspend fun markShown(
        userId: Long,
        result: TeamAttendanceResultKey,
    )
}
