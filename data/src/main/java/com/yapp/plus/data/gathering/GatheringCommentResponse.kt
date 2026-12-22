package com.yapp.plus.data.gathering

import kotlinx.serialization.Serializable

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
)
