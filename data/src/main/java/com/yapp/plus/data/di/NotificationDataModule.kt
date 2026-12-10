package com.yapp.plus.data.di

import android.content.Context
import com.yapp.plus.data.notification.NotificationDataSource
import com.yapp.plus.data.notification.NotificationDeviceDataSource
import com.yapp.plus.data.notification.NotificationDeviceRemoteDataSource
import com.yapp.plus.data.notification.NotificationDeviceRepositoryImpl
import com.yapp.plus.data.notification.NotificationPreferenceDataSource
import com.yapp.plus.data.notification.NotificationPreferenceLocalDataSource
import com.yapp.plus.data.notification.NotificationPreferenceRepositoryImpl
import com.yapp.plus.data.notification.NotificationRemoteDataSource
import com.yapp.plus.data.notification.NotificationRepositoryImpl
import com.yapp.plus.domain.notification.repository.NotificationDeviceRepository
import com.yapp.plus.domain.notification.repository.NotificationPreferenceRepository
import com.yapp.plus.domain.notification.repository.NotificationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NotificationDataModule {
    @Provides
    @Singleton
    fun provideNotificationDeviceSource(client: HttpClient): NotificationDeviceDataSource =
        NotificationDeviceRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideDeviceRepo(source: NotificationDeviceDataSource): NotificationDeviceRepository =
        NotificationDeviceRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideNotificationSource(client: HttpClient): NotificationDataSource = NotificationRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideNotifications(source: NotificationDataSource): NotificationRepository =
        NotificationRepositoryImpl(source)

    @Provides
    @Singleton
    fun preferenceSource(
        @ApplicationContext context: Context,
    ): NotificationPreferenceDataSource = NotificationPreferenceLocalDataSource(context)

    @Provides
    @Singleton
    fun preferences(source: NotificationPreferenceDataSource): NotificationPreferenceRepository =
        NotificationPreferenceRepositoryImpl(source)
}
