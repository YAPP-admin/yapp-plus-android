package com.yapp.plus.domain.gathering.repository

import com.yapp.plus.domain.gathering.model.GatheringActivity
import com.yapp.plus.domain.gathering.model.GatheringComments
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringLike
import com.yapp.plus.domain.gathering.model.GatheringPage
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.result.YappResult

interface GatheringRepository {
    suspend fun fetchGatherings(
        filter: GatheringFilter,
        cursor: String? = null,
    ): YappResult<GatheringPage, GatheringFailure>

    suspend fun fetchParticipants(id: Long): YappResult<GatheringParticipants, GatheringFailure>

    suspend fun fetchActivity(
        id: Long,
        cursor: String? = null,
    ): YappResult<GatheringActivity, GatheringFailure>

    suspend fun fetchPost(
        id: Long,
        postId: Long,
    ): YappResult<GatheringPost, GatheringFailure>

    suspend fun fetchComments(
        id: Long,
        postId: Long,
        cursor: String? = null,
    ): YappResult<GatheringComments, GatheringFailure>

    suspend fun changeLike(
        id: Long,
        postId: Long,
        isLiked: Boolean,
    ): YappResult<GatheringLike, GatheringFailure>

    suspend fun deletePost(
        id: Long,
        postId: Long,
    ): YappResult<Unit, GatheringFailure>
}
