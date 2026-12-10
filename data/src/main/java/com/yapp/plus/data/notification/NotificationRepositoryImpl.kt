package com.yapp.plus.data.notification

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.notification.model.NotificationPage
import com.yapp.plus.domain.notification.repository.NotificationRepository

class NotificationRepositoryImpl(
    private val source: NotificationDataSource,
) : NotificationRepository {
    override suspend fun fetchNotifications(cursor: String?): NotificationPage =
        invokeRequestOrThrow { source.fetchNotifications(cursor).toDomain() }
}
