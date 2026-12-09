package com.yapp.plus.feature.home.model

data class HomeNoticeUiModel(
    val id: Long,
    val title: String,
    val isSessionNotice: Boolean,
    val isAssignmentNotice: Boolean = false,
)
