package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringLike
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringPostLikeResponse(
    val likedByMe: Boolean,
    val likeCount: Long,
) {
    fun toDomain(): GatheringLike {
        require(likeCount >= 0)
        return GatheringLike(likedByMe, likeCount)
    }
}
