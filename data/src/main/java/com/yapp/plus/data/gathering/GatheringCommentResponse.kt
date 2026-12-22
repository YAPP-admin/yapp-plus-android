package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringComment
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class GatheringCommentResponse(
    val id: Long,
    val authorId: Long?,
    val authorName: String,
    val authorProfileImageUrl: String?,
    val body: String,
    val createdAt: String,
    val edited: Boolean,
    val editedAt: String?,
    val canEdit: Boolean,
    val canDelete: Boolean,
) {
    fun toDomain(): GatheringComment {
        require(id > 0)
        Instant.parse(createdAt)
        return GatheringComment(
            id,
            authorId,
            authorName,
            authorProfileImageUrl.imageUrl(),
            body,
            createdAt,
            edited,
        )
    }
}
