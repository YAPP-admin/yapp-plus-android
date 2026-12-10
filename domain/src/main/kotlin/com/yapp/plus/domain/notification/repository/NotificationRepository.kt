package com.yapp.plus.domain.notification.repository

import com.yapp.plus.domain.notification.model.NotificationPage

interface NotificationRepository {
    suspend fun fetchNotifications(cursor: String? = null): NotificationPage
}
