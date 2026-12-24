package com.yapp.plus.data.attendance.team

internal interface TeamVerificationsDataSource {
    suspend fun fetchCurrentWeekProgress(): TeamVerificationProgressResponse

    suspend fun fetchSessions(generationId: Long): TeamVerificationSessionsResponse

    suspend fun fetchFeed(sessionId: Long): TeamVerificationFeedResponse
}
