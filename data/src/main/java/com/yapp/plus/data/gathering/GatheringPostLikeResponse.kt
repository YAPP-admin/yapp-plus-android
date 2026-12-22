package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringPostLikeResponse(
    val likedByMe: Boolean,
    val likeCount: Long,
)
