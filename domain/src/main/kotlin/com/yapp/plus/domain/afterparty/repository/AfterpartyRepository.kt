package com.yapp.plus.domain.afterparty.repository

import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartyScope
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.result.YappResult

interface AfterpartyRepository {
    suspend fun fetchAfterparties(
        filter: AfterpartyFilter,
        cursor: String? = null,
    ): YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure>

    suspend fun fetchAfterparties(
        filter: AfterpartyFilter,
        cursor: String?,
        scope: AfterpartyScope,
    ): YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure> =
        when (scope) {
            AfterpartyScope.INVITED -> fetchAfterparties(filter, cursor)
            AfterpartyScope.SETTLEMENT -> YappResult.Failure(AfterpartyFailure.Unavailable)
        }

    suspend fun fetchAfterparty(id: Long): YappResult<AfterpartyDetail, AfterpartyFailure>

    suspend fun fetchAttendees(
        id: Long,
        cursor: String? = null,
    ): YappResult<AfterpartyPage<AfterpartyPerson>, AfterpartyFailure>

    suspend fun updateResponse(
        id: Long,
        response: AfterpartyResponse,
    ): YappResult<AfterpartyResponse, AfterpartyFailure>
}
