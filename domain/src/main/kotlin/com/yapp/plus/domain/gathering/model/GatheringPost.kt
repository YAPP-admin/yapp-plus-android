package com.yapp.plus.domain.gathering.model

data class GatheringPost(
    val id: Long,
    val week: Int,
    val createdAt: String,
    val authorId: Long?,
    val authorName: String?,
    val authorProfileImageUrl: String?,
    val body: String?,
    val photoUrls: List<String>,
    val photoCount: Int,
    val likeCount: Long,
    val commentCount: Long,
    val isLikedByMe: Boolean,
)
