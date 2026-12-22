package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringWeek
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringActivityWeekResponse(
    val week: Int,
    val completed: Boolean,
) {
    fun toDomain(): GatheringWeek {
        require(week in 1..14)
        return GatheringWeek(week, completed)
    }
}
