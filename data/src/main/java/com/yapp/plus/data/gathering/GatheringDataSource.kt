package com.yapp.plus.data.gathering

internal interface GatheringDataSource {
    suspend fun fetchGatherings(
        filter: String,
        cursor: String?,
    ): GatheringListResponse

    suspend fun fetchParticipants(id: Long): GatheringParticipantsResponse

    suspend fun fetchActivity(
        id: Long,
        cursor: String?,
    ): GatheringActivityResponse

    suspend fun fetchPost(
        id: Long,
        postId: Long,
    ): GatheringActivityPostDetailResponse

    suspend fun fetchComments(
        id: Long,
        postId: Long,
        cursor: String?,
    ): GatheringCommentPageResponse

    suspend fun changeLike(
        id: Long,
        postId: Long,
        isLiked: Boolean,
    ): GatheringPostLikeResponse

    suspend fun deletePost(
        id: Long,
        postId: Long,
    )
}
