package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringActivityResponse(
    val weeks: List<GatheringActivityWeekResponse>,
    val canWrite: Boolean,
    val items: List<GatheringActivityPostResponse>,
    val nextCursor: String?,
)
