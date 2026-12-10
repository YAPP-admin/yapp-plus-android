package com.yapp.plus.domain.notification.model

import java.time.LocalDate

data class Notification(
    val id: Long,
    val content: String,
    val sentDate: LocalDate,
    val postId: Long?,
    val sessionId: Long? = null,
    val settlement: SettlementNotificationTarget? = null,
    val opensHome: Boolean = false,
)
