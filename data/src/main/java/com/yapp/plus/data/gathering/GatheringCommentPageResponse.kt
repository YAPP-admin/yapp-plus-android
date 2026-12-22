package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringCommentPageResponse(
    val items: List<GatheringCommentResponse>,
    val nextCursor: String?,
)
