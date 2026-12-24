package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.domain.attendance.model.TeamVerificationProgress
import com.yapp.plus.domain.attendance.model.TeamVerificationSession
import com.yapp.plus.domain.result.YappResult

interface TeamVerificationsRepository {
    suspend fun fetchCurrentWeekProgress(): YappResult<TeamVerificationProgress?, TeamVerificationFailure>

    suspend fun fetchSessions(generationId: Long): YappResult<List<TeamVerificationSession>, TeamVerificationFailure>

    suspend fun fetchFeed(sessionId: Long): YappResult<TeamVerificationFeed, TeamVerificationFailure>
}
