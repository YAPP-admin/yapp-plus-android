package com.yapp.plus.data.notification

import com.yapp.plus.data.network.CURSOR_QUERY_KEY
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

private const val NOTIFICATIONS_PATH = "users/me/notifications"

class NotificationRemoteDataSource(
    private val client: HttpClient,
) : NotificationDataSource {
    override suspend fun fetchNotifications(cursor: String?): NotificationPageData =
        client
            .get(NOTIFICATIONS_PATH) {
                cursor?.let { parameter(CURSOR_QUERY_KEY, it) }
            }.body<NotificationPageResponse>()
            .toData()
}
