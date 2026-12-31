package com.yapp.plus.domain.gathering.model

data class GatheringListPage(
    val items: List<GatheringListItem>,
    val nextCursor: String?,
)
