package com.yapp.plus.di

import com.yapp.plus.core.network.auth.TokenStore
import com.yapp.plus.domain.notification.repository.NotificationDeviceRepository
import com.yapp.plus.domain.notification.repository.NotificationPreferenceRepository
import com.yapp.plus.notification.FirebasePushEnvironment
import com.yapp.plus.notification.PushEnvironment
import com.yapp.plus.notification.PushRegistration
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NotificationModule {
    @Provides
    @Singleton
    fun registration(
        environment: PushEnvironment,
        tokenStore: TokenStore,
        repository: NotificationDeviceRepository,
        preferences: NotificationPreferenceRepository,
    ): PushRegistration = PushRegistration(environment, tokenStore, repository, preferences)

    @Provides
    fun environment(environment: FirebasePushEnvironment): PushEnvironment = environment
}
