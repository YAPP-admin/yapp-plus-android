package com.yapp.plus.data.attendance.team

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class TeamVerificationsRemoteDataSource(
    private val client: HttpClient,
) : TeamVerificationsDataSource {
    override suspend fun fetchCurrentWeekProgress(): TeamVerificationProgressResponse =
        client.get("sessions/current-week/team-attendance-photos").body()

    override suspend fun fetchSessions(generationId: Long): TeamVerificationSessionsResponse =
        client.get("generations/$generationId/team-attendance-photos").body()

    override suspend fun fetchFeed(sessionId: Long): TeamVerificationFeedResponse =
        client.get("${TeamAttendancePaths.photos(sessionId)}/feed").body()
}
