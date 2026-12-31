package com.yapp.plus.data.gathering

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.repository.GatheringRepository
import com.yapp.plus.domain.result.YappResult

internal class GatheringRepositoryImpl(
    private val source: GatheringDataSource,
) : GatheringRepository {
    override suspend fun fetchGatherings(
        filter: GatheringFilter,
        cursor: String?,
    ) = request {
        source.fetchGatherings(filter.toApiValue(), cursor.validatedCursor()).toDomain()
    }

    override suspend fun fetchParticipants(id: Long) =
        request {
            require(id > 0)
            source.fetchParticipants(id).also { require(it.id == id) }.toDomain()
        }

    override suspend fun fetchActivity(
        id: Long,
        cursor: String?,
    ) = request(GatheringFailure.NotStarted) {
        require(id > 0)
        source.fetchActivity(id, cursor.validatedCursor()).toDomain()
    }

    override suspend fun fetchPost(
        id: Long,
        postId: Long,
    ) = request {
        require(id > 0 && postId > 0)
        source.fetchPost(id, postId).also { require(it.id == postId) }.toDomain()
    }

    override suspend fun fetchComments(
        id: Long,
        postId: Long,
        cursor: String?,
    ) = request {
        require(id > 0 && postId > 0)
        source.fetchComments(id, postId, cursor.validatedCursor()).toDomain()
    }

    override suspend fun changeLike(
        id: Long,
        postId: Long,
        isLiked: Boolean,
    ) = request {
        require(id > 0 && postId > 0)
        source.changeLike(id, postId, isLiked).toDomain()
    }

    override suspend fun deletePost(
        id: Long,
        postId: Long,
    ) = request {
        require(id > 0 && postId > 0)
        source.deletePost(id, postId)
    }

    private suspend fun <T> request(
        conflict: GatheringFailure = GatheringFailure.Closed,
        block: suspend () -> T,
    ): YappResult<T, GatheringFailure> =
        when (val result = invokeRequest(block)) {
            is NetworkRequestResult.Success -> YappResult.Success(result.data)
            is NetworkRequestResult.Error ->
                YappResult.Failure(
                    when ((result.error as? NetworkRequestError.Http)?.statusCode) {
                        401, 403 -> GatheringFailure.Forbidden
                        404 -> GatheringFailure.NotFound
                        409 -> conflict
                        else -> GatheringFailure.Unavailable
                    },
                )
        }
}
