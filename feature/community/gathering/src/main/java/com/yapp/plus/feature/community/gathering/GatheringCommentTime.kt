package com.yapp.plus.feature.community.gathering

import androidx.annotation.StringRes
import java.time.Duration
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DesignSystemR

internal data class GatheringCommentTime(
    @get:StringRes val label: Int,
    val count: Long = 0,
) {
    companion object {
        fun from(
            createdAt: Instant,
            now: Instant,
        ): GatheringCommentTime {
            val elapsed = Duration.between(createdAt, now)
            return when {
                elapsed.toMinutes() < 1 -> GatheringCommentTime(DesignSystemR.string.gathering_now)
                elapsed.toHours() < 1 ->
                    GatheringCommentTime(DesignSystemR.string.gathering_minutes_ago, elapsed.toMinutes())
                elapsed.toDays() < 1 ->
                    GatheringCommentTime(DesignSystemR.string.gathering_hours_ago, elapsed.toHours())
                else -> GatheringCommentTime(DesignSystemR.string.gathering_days_ago, elapsed.toDays())
            }
        }
    }
}
