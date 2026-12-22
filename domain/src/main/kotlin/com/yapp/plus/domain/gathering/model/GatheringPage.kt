package com.yapp.plus.domain.gathering.model

data class GatheringPage(
    val items: List<GatheringCard>,
    val nextCursor: String?,
)
