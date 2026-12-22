package com.yapp.plus.domain.gathering.model

data class GatheringCard(
    val id: Long,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val recruitmentClosesAt: String,
    val isRecruiting: Boolean,
    val participantCount: Int,
    val capacity: Int,
)
