package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringListPage
import com.yapp.plus.domain.gathering.model.GatheringPage
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringListResponse(
    val items: List<GatheringListItemResponse>,
    val nextCursor: String?,
) {
    fun toDomain(): GatheringPage =
        GatheringPage(
            items.map {
                require(it is GatheringCardResponse)
                it.toDomain()
            },
            nextCursor.validatedCursor(),
        )

    fun toListPage(): GatheringListPage =
        GatheringListPage(
            items.map { it.toDomain() },
            nextCursor.validatedCursor(),
        )
}
