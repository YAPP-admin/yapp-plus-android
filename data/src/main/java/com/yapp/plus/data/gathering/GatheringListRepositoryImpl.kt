package com.yapp.plus.data.gathering

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.repository.GatheringListRepository
import com.yapp.plus.domain.result.YappResult

internal class GatheringListRepositoryImpl(
    private val source: GatheringDataSource,
) : GatheringListRepository {
    override suspend fun fetchList(
        filter: GatheringFilter,
        cursor: String?,
    ) = when (
        val result =
            invokeRequest {
                source
                    .fetchGatherings(filter.toApiValue(), cursor.validatedCursor())
                    .toListPage()
            }
    ) {
        is NetworkRequestResult.Success -> YappResult.Success(result.data)
        is NetworkRequestResult.Error ->
            YappResult.Failure(
                when ((result.error as? NetworkRequestError.Http)?.statusCode) {
                    401, 403 -> GatheringFailure.Forbidden
                    404 -> GatheringFailure.NotFound
                    else -> GatheringFailure.Unavailable
                },
            )
    }
}
