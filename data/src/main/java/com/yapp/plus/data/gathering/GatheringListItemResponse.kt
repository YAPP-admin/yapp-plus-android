package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringListItem
import kotlinx.serialization.Serializable

@Serializable(with = GatheringListItemSerializer::class)
internal sealed interface GatheringListItemResponse {
    fun toDomain(): GatheringListItem
}
