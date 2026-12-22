package com.yapp.plus.domain.gathering.model

data class GatheringComments(
    val items: List<GatheringComment>,
    val nextCursor: String?,
)
