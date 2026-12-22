package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringComments
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringCommentPageResponse(
    val items: List<GatheringCommentResponse>,
    val nextCursor: String?,
) {
    fun toDomain(): GatheringComments =
        GatheringComments(
            items.map { it.toDomain() },
            nextCursor.validatedCursor(),
        )
}
