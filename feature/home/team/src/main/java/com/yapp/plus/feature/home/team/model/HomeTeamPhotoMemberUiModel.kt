package com.yapp.plus.feature.home.team.model

data class HomeTeamPhotoMemberUiModel(
    val membershipId: Long,
    val name: String,
    val roleLabel: String? = null,
    val isCurrentUser: Boolean = false,
    val isSelected: Boolean = false,
)
