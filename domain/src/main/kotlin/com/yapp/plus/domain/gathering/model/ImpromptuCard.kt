package com.yapp.plus.domain.gathering.model

import java.time.LocalDate
import java.time.LocalTime

data class ImpromptuCard(
    override val id: Long,
    val title: String,
    val body: String,
    val thumbnailUrl: String?,
    val startsDate: LocalDate,
    val startsTime: LocalTime?,
    val isRecruiting: Boolean,
    val participantCount: Int,
    val capacity: Int,
) : GatheringListItem {
    override val type: GatheringType
        get() = GatheringType.IMPROMPTU
}
