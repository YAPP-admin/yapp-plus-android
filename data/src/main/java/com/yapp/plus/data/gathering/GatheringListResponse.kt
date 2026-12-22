package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringListResponse(
    val items: List<GatheringCardResponse>,
    val nextCursor: String?,
)
