package com.yapp.plus.domain.gathering.model

sealed interface GatheringListItem {
    val id: Long
    val type: GatheringType

    val key: GatheringListKey
        get() = GatheringListKey(type, id)
}
