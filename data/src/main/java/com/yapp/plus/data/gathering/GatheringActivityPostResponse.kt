package com.yapp.plus.data.gathering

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
)
