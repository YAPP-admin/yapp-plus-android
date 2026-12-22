package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringActivityWeekResponse(
    val week: Int,
    val completed: Boolean,
)
