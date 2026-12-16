package com.yapp.plus.data.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartyScope

internal interface AfterpartyDataSource {
    suspend fun fetchList(
        filter: AfterpartyFilter,
        cursor: String?,
        scope: AfterpartyScope,
    ): CursorResponse<AfterpartySummaryResponse>

    suspend fun fetchDetail(id: Long): AfterpartyDetailResponse

    suspend fun fetchAttendees(
        id: Long,
        cursor: String?,
    ): CursorResponse<AfterpartyPersonResponse>

    suspend fun updateResponse(
        id: Long,
        response: AfterpartyResponse,
    ): AfterpartyVoteResponse
}
