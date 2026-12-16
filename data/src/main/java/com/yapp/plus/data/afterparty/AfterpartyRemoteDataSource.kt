package com.yapp.plus.data.afterparty

import com.yapp.plus.data.network.CURSOR_QUERY_KEY
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartyScope
import io.ktor.client.HttpClient
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private const val AFTERPARTIES_PATH = "afterparties"
private const val FILTER_QUERY_KEY = "filter"
private const val RESPONSE_BODY_KEY = "response"

internal class AfterpartyRemoteDataSource(
    private val client: HttpClient,
) : AfterpartyDataSource {
    override suspend fun fetchList(
        filter: AfterpartyFilter,
        cursor: String?,
        scope: AfterpartyScope,
    ): CursorResponse<AfterpartySummaryResponse> =
        client.afterpartyGet(AFTERPARTIES_PATH) {
            append(FILTER_QUERY_KEY, filter.name)
            if (scope != AfterpartyScope.INVITED) append("scope", scope.name)
            cursor?.let { append(CURSOR_QUERY_KEY, it) }
        }

    override suspend fun fetchDetail(id: Long): AfterpartyDetailResponse =
        client.afterpartyGet("$AFTERPARTIES_PATH/$id")

    override suspend fun fetchAttendees(
        id: Long,
        cursor: String?,
    ): CursorResponse<AfterpartyPersonResponse> =
        client.afterpartyGet("$AFTERPARTIES_PATH/$id/attendees") {
            cursor?.let { append(CURSOR_QUERY_KEY, it) }
        }

    override suspend fun updateResponse(
        id: Long,
        response: AfterpartyResponse,
    ): AfterpartyVoteResponse =
        client.afterpartyPut(
            "$AFTERPARTIES_PATH/$id/response",
            buildJsonObject { put(RESPONSE_BODY_KEY, response.name) },
        )
}
