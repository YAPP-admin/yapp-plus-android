package com.yapp.plus.feature.community.afterparty

import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyFilter
import com.yapp.plus.domain.afterparty.AfterpartyPage
import com.yapp.plus.domain.afterparty.AfterpartyRepository
import com.yapp.plus.domain.afterparty.AfterpartySummary
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred

internal class FakeAfterpartyBannerRepository : AfterpartyRepository by FakeAfterparties() {
    var response =
        CompletableDeferred<YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure>>()
    val filters = mutableListOf<AfterpartyFilter>()

    override suspend fun fetchAfterparties(
        filter: AfterpartyFilter,
        cursor: String?,
    ): YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure> {
        filters += filter
        return response.await()
    }
}
