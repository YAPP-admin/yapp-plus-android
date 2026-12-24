package com.yapp.plus.data.attendance.team

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import com.yapp.plus.domain.result.YappResult

internal class TeamVerificationsRepositoryImpl(
    private val source: TeamVerificationsDataSource,
) : TeamVerificationsRepository {
    override suspend fun fetchCurrentWeekProgress() =
        when (
            val result =
                invokeRequest {
                    source.fetchCurrentWeekProgress().toDomain()
                }
        ) {
            is NetworkRequestResult.Success -> YappResult.Success(result.data)
            is NetworkRequestResult.Error -> {
                val statusCode = (result.error as? NetworkRequestError.Http)?.statusCode
                if (statusCode == 404) {
                    YappResult.Success(null)
                } else {
                    YappResult.Failure(result.error.toVerificationFailure())
                }
            }
        }

    override suspend fun fetchSessions(generationId: Long) =
        request {
            source.fetchSessions(generationId).sessions.map(TeamVerificationSessionResponse::toDomain)
        }

    override suspend fun fetchFeed(sessionId: Long) =
        request {
            source.fetchFeed(sessionId).toDomain()
        }

    private suspend fun <T> request(call: suspend () -> T): YappResult<T, TeamVerificationFailure> =
        when (val result = invokeRequest(call)) {
            is NetworkRequestResult.Success -> YappResult.Success(result.data)
            is NetworkRequestResult.Error -> YappResult.Failure(result.error.toVerificationFailure())
        }
}

private fun NetworkRequestError.toVerificationFailure(): TeamVerificationFailure =
    if (this is NetworkRequestError.Http && statusCode == 403) {
        TeamVerificationFailure.NOT_ELIGIBLE
    } else {
        TeamVerificationFailure.UNAVAILABLE
    }
