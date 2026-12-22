package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringPost
import kotlinx.serialization.Serializable

@Serializable
internal data class GatheringActivityPostDetailResponse(
    val id: Long,
    val week: Int,
    val createdAt: String,
    val authorId: Long?,
    val authorName: String,
    val authorProfileImageUrl: String?,
    val body: String?,
    val photoUrls: List<String>,
    val photoReferences: List<String>,
    val likeCount: Long,
    val commentCount: Long,
    val likedByMe: Boolean,
) {
    fun toDomain(): GatheringPost {
        validatePost(id, week, createdAt, likeCount, commentCount)
        require(photoUrls.size in 1..10 && photoReferences.size == photoUrls.size)
        val urls = photoUrls.map { requireNotNull(it.imageUrl()) }
        return GatheringPost(
            id,
            week,
            createdAt,
            authorId,
            authorName,
            authorProfileImageUrl.imageUrl(),
            body,
            urls,
            urls.size,
            likeCount,
            commentCount,
            likedByMe,
        )
    }
}
