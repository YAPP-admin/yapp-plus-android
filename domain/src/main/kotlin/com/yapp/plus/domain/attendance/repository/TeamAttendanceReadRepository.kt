package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.TeamAttendancePhoto
import com.yapp.plus.domain.attendance.model.TeamAttendanceRoster

interface TeamAttendanceReadRepository {
    suspend fun fetchTeamRoster(sessionId: Long): TeamAttendanceRoster

    suspend fun fetchLatestPhoto(sessionId: Long): TeamAttendancePhoto?
}
