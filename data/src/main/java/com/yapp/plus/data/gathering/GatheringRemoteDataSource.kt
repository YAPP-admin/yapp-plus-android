package com.yapp.plus.data.gathering

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.http.HttpStatusCode

internal class GatheringRemoteDataSource(
    private val client: HttpClient,
) : GatheringDataSource {
    override suspend fun fetchGatherings(
        filter: String,
        cursor: String?,
    ): GatheringListResponse =
        client
            .get("gatherings") {
                parameter("filter", filter)
                cursor?.let { parameter("cursor", it) }
            }.body()

    override suspend fun fetchParticipants(id: Long): GatheringParticipantsResponse =
        client.get("gatherings/$id/participants").body()

    override suspend fun fetchActivity(
        id: Long,
        cursor: String?,
    ): GatheringActivityResponse =
        client.get("gatherings/$id/activity") { cursor?.let { parameter("cursor", it) } }.body()

    override suspend fun fetchPost(
        id: Long,
        postId: Long,
    ): GatheringActivityPostDetailResponse = client.get("gatherings/$id/posts/$postId").body()

    override suspend fun fetchComments(
        id: Long,
        postId: Long,
        cursor: String?,
    ): GatheringCommentPageResponse =
        client
            .get("gatherings/$id/posts/$postId/comments") {
                cursor?.let {
                    parameter(
                        "cursor",
                        it,
                    )
                }
            }.body()

    override suspend fun changeLike(
        id: Long,
        postId: Long,
        isLiked: Boolean,
    ): GatheringPostLikeResponse {
        val path = "gatherings/$id/posts/$postId/likes/me"
        return (if (isLiked) client.put(path) else client.delete(path)).body()
    }

    override suspend fun deletePost(
        id: Long,
        postId: Long,
    ) {
        check(client.delete("gatherings/$id/posts/$postId").status == HttpStatusCode.NoContent)
    }
}
