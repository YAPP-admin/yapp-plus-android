package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListPage
import com.yapp.plus.domain.gathering.repository.GatheringListRepository
import com.yapp.plus.domain.result.YappResult

internal class FakeGatheringListRepository : GatheringListRepository {
    val calls = mutableListOf<Pair<GatheringFilter, String?>>()
    var fetch: suspend (GatheringFilter, String?) -> YappResult<
        GatheringListPage,
        GatheringFailure,
    > = { _, _ -> YappResult.Success(GatheringListPage(emptyList(), null)) }

    override suspend fun fetchList(
        filter: GatheringFilter,
        cursor: String?,
    ): YappResult<GatheringListPage, GatheringFailure> {
        calls += filter to cursor
        return fetch(filter, cursor)
    }
}
