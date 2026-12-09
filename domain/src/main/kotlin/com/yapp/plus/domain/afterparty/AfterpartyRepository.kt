package com.yapp.plus.domain.afterparty

import com.yapp.plus.domain.result.YappResult

interface AfterpartyRepository {
    suspend fun fetchAfterparties(
        filter: AfterpartyFilter,
        cursor: String? = null,
    ): YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure>

    suspend fun fetchAllAfterparties(filter: AfterpartyFilter): YappResult<List<AfterpartySummary>, AfterpartyFailure>

    suspend fun fetchAfterparty(id: Long): YappResult<AfterpartyDetail, AfterpartyFailure>

    suspend fun fetchAllAttendees(id: Long): YappResult<List<AfterpartyPerson>, AfterpartyFailure>

    suspend fun updateResponse(
        id: Long,
        response: AfterpartyResponse,
    ): YappResult<AfterpartyResponse, AfterpartyFailure>
}
