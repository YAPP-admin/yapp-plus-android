package com.yapp.plus.data.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository

internal class AfterpartyRepositoryImpl(
    private val source: AfterpartyDataSource,
) : AfterpartyRepository {
    override suspend fun fetchAfterparties(
        filter: AfterpartyFilter,
        cursor: String?,
    ) = invokeAfterpartyRequest {
        source.fetchList(filter, cursor).toDomain(AfterpartySummaryResponse::toDomain)
    }

    override suspend fun fetchAllAfterparties(filter: AfterpartyFilter) =
        fetchAllPages(idOf = { it.id }) { cursor -> fetchAfterparties(filter, cursor) }

    override suspend fun fetchAfterparty(id: Long) = invokeAfterpartyRequest { source.fetchDetail(id).toDomain() }

    override suspend fun fetchAllAttendees(id: Long) =
        fetchAllPages(idOf = { it.recipientId }) { cursor ->
            invokeAfterpartyRequest {
                source.fetchAttendees(id, cursor).toDomain(AfterpartyPersonResponse::toDomain)
            }
        }

    override suspend fun updateResponse(
        id: Long,
        response: AfterpartyResponse,
    ) = invokeAfterpartyRequest { source.updateResponse(id, response).response }
}
