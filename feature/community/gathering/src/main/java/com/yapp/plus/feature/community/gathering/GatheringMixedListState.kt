package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListItem

data class GatheringMixedListState(
    val filter: GatheringFilter = GatheringFilter.ALL,
    val page: GatheringPageState<GatheringListItem> = GatheringPageState(),
    val isRefreshing: Boolean = false,
)
