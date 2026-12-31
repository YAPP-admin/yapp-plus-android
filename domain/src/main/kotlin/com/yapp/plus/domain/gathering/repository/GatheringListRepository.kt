package com.yapp.plus.domain.gathering.repository

import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListPage
import com.yapp.plus.domain.result.YappResult

interface GatheringListRepository {
    suspend fun fetchList(
        filter: GatheringFilter,
        cursor: String? = null,
    ): YappResult<GatheringListPage, GatheringFailure>
}
