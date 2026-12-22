package com.yapp.plus.domain.gathering.model

data class GatheringComment(
    val id: Long,
    val authorId: Long?,
    val authorName: String,
    val authorProfileImageUrl: String?,
    val body: String,
    val createdAt: String,
    val isEdited: Boolean,
)
