package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.core.designsystem.R as DSR

sealed interface ImpromptuCreateEvent {
    enum class Field { Title, Body, Capacity, OpenChat }

    enum class Picker(
        val description: Int,
    ) {
        Photo(DSR.string.impromptu_pick_photo),
        StartsDate(DSR.string.impromptu_pick_start_date),
        StartsTime(DSR.string.impromptu_pick_start_time),
        DeadlineDate(DSR.string.impromptu_pick_deadline_date),
        DeadlineTime(DSR.string.impromptu_pick_deadline_time),
    }

    data class TextChanged(
        val field: Field,
        val value: String,
    ) : ImpromptuCreateEvent

    data class Pick(
        val target: Picker,
    ) : ImpromptuCreateEvent

    data class TimeUndecidedChanged(
        val isUndecided: Boolean,
    ) : ImpromptuCreateEvent

    data object RemovePhoto : ImpromptuCreateEvent

    data class PhotoFailed(
        val uri: String,
    ) : ImpromptuCreateEvent

    data object Submit : ImpromptuCreateEvent

    data object Back : ImpromptuCreateEvent
}
