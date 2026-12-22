package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringActivity
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringComments
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringLike
import com.yapp.plus.domain.gathering.model.GatheringPage
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.gathering.model.GatheringWeek
import com.yapp.plus.domain.gathering.repository.GatheringRepository
import com.yapp.plus.domain.result.YappResult

internal class FakeGatheringRepository : GatheringRepository {
    val card = GatheringCard(1, "모임", "소개", null, "2026-12-21T00:00:00Z", false, 2, 4)
    val post =
        GatheringPost(
            7,
            2,
            "2026-12-21T00:00:00Z",
            3,
            "작성자",
            null,
            null,
            listOf("https://test/image"),
            1,
            4,
            0,
            false,
        )
    var list: suspend (
        GatheringFilter,
        String?,
    ) -> YappResult<
        GatheringPage,
        GatheringFailure,
    > = {
        _,
        _,
        ->
        YappResult.Success(
            GatheringPage(
                listOf(card),
                null,
            ),
        )
    }
    var activity: suspend () -> YappResult<GatheringActivity, GatheringFailure> = {
        YappResult.Success(
            GatheringActivity(
                listOf(
                    GatheringWeek(
                        2,
                        true,
                    ),
                ),
                true,
                listOf(post),
                null,
            ),
        )
    }
    var detail: suspend () -> YappResult<
        GatheringPost,
        GatheringFailure,
    > = { YappResult.Success(post) }
    var like: suspend () -> YappResult<
        GatheringLike,
        GatheringFailure,
    > = {
        YappResult.Success(
            GatheringLike(
                true,
                5,
            ),
        )
    }
    var deletion: suspend () -> YappResult<Unit, GatheringFailure> = { YappResult.Success(Unit) }
    var comments: suspend () -> YappResult<
        GatheringComments,
        GatheringFailure,
    > = {
        YappResult.Success(
            GatheringComments(
                emptyList(),
                null,
            ),
        )
    }
    var likes = 0
    var deletes = 0
    var detailCalls = 0

    override suspend fun fetchGatherings(
        filter: GatheringFilter,
        cursor: String?,
    ) = list(
        filter,
        cursor,
    )

    override suspend fun fetchParticipants(id: Long) =
        YappResult.Success(
            GatheringParticipants(
                1,
                "모임",
                "소개",
                null,
                2,
                4,
                emptyList(),
            ),
        )

    override suspend fun fetchActivity(
        id: Long,
        cursor: String?,
    ) = activity()

    override suspend fun fetchPost(
        id: Long,
        postId: Long,
    ): YappResult<
        GatheringPost,
        GatheringFailure,
    > {
        detailCalls++
        return detail()
    }

    override suspend fun fetchComments(
        id: Long,
        postId: Long,
        cursor: String?,
    ) = comments()

    override suspend fun changeLike(
        id: Long,
        postId: Long,
        isLiked: Boolean,
    ): YappResult<
        GatheringLike,
        GatheringFailure,
    > {
        likes++
        return like()
    }

    override suspend fun deletePost(
        id: Long,
        postId: Long,
    ): YappResult<
        Unit,
        GatheringFailure,
    > {
        deletes++
        return deletion()
    }
}
