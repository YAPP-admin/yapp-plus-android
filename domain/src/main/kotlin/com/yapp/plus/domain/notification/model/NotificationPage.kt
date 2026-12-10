package com.yapp.plus.domain.notification.model

data class NotificationPage(
    val items: List<Notification>,
    val nextCursor: String?,
)
