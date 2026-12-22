package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringActivity
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringActivityResponse(
    val weeks: List<GatheringActivityWeekResponse>,
    val canWrite: Boolean,
    val items: List<GatheringActivityPostResponse>,
    val nextCursor: String?,
) {
    fun toDomain(): GatheringActivity {
        require(weeks.map { it.week }.distinct().size == weeks.size)
        return GatheringActivity(
            weeks.map { it.toDomain() },
            canWrite,
            items.map { it.toDomain() },
            nextCursor.validatedCursor(),
        )
    }
}
