package com.yapp.plus.data.gathering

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
)
