package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringFilter

data class GatheringListState(
    val filter: GatheringFilter = GatheringFilter.GATHERING,
    val page: GatheringPageState<GatheringCard> = GatheringPageState(),
)
