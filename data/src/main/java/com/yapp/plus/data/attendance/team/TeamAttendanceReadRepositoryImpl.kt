package com.yapp.plus.data.attendance.team

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.attendance.model.TeamAttendancePhoto
import com.yapp.plus.domain.attendance.model.TeamAttendanceRoster
import com.yapp.plus.domain.attendance.repository.TeamAttendanceReadRepository

class TeamAttendanceReadRepositoryImpl(
    private val dataSource: TeamAttendanceReadDataSource,
) : TeamAttendanceReadRepository {
    override suspend fun fetchTeamRoster(sessionId: Long): TeamAttendanceRoster =
        invokeRequestOrThrow { dataSource.fetchTeamRoster(sessionId).toDomain() }

    override suspend fun fetchLatestPhoto(sessionId: Long): TeamAttendancePhoto? =
        invokeRequestOrThrow { dataSource.fetchLatestPhoto(sessionId)?.toDomain() }
}
