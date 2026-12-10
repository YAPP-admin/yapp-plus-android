package com.yapp.plus.domain.notification.repository

interface NotificationPreferenceRepository {
    suspend fun fetchEnabled(): Boolean

    suspend fun updateEnabled(enabled: Boolean)
}
