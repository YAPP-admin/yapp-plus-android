package com.yapp.plus.feature.home.notification.model

import com.yapp.plus.domain.notification.model.SettlementNotificationTarget

data class HomeNotificationUiModel(
    val id: Long,
    val message: String,
    val dateLabel: String,
    val postId: Long? = null,
    val sessionId: Long? = null,
    val settlement: SettlementNotificationTarget? = null,
    val opensHome: Boolean = false,
)
