package com.yapp.plus.domain.gathering.model

data class GatheringActivity(
    val weeks: List<GatheringWeek>,
    val canWrite: Boolean,
    val posts: List<GatheringPost>,
    val nextCursor: String?,
)
