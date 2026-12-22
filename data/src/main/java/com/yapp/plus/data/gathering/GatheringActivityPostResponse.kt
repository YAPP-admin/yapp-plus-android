package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringPost
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringActivityPostResponse(
    val id: Long,
    val week: Int,
    val createdAt: String,
    val authorId: Long,
    val authorName: String?,
    val body: String?,
    val photoPreviewReferences: List<String>,
    val photoCount: Int,
    val likeCount: Long,
    val commentCount: Long,
    val likedByMe: Boolean,
) {
    fun toDomain(): GatheringPost {
        validatePost(id, week, createdAt, likeCount, commentCount)
        require(photoCount in 1..10)
        return GatheringPost(
            id,
            week,
            createdAt,
            authorId,
            authorName,
            null,
            body,
            photoPreviewReferences.mapNotNull { it.imageUrl() },
            photoCount,
            likeCount,
            commentCount,
            likedByMe,
        )
    }
}
