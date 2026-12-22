package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringPage
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringListResponse(
    val items: List<GatheringCardResponse>,
    val nextCursor: String?,
) {
    fun toDomain(): GatheringPage =
        GatheringPage(
            items.map { it.toDomain() },
            nextCursor.validatedCursor(),
        )
}
