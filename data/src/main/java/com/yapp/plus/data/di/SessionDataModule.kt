package com.yapp.plus.data.di

import android.content.Context
import com.yapp.plus.data.session.DeviceSessionDistanceDataSource
import com.yapp.plus.data.session.SessionDistanceDataSource
import com.yapp.plus.data.session.SessionDistanceRepositoryImpl
import com.yapp.plus.data.session.SessionScheduleDataSource
import com.yapp.plus.data.session.SessionScheduleRemoteDataSource
import com.yapp.plus.data.session.SessionScheduleRepositoryImpl
import com.yapp.plus.domain.session.repository.SessionDistanceRepository
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object SessionDataModule {
    @Provides
    @Singleton
    fun provideSessionScheduleDataSource(client: HttpClient): SessionScheduleDataSource =
        SessionScheduleRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideSessionSchedule(source: SessionScheduleDataSource): SessionScheduleRepository =
        SessionScheduleRepositoryImpl(source)

    @Provides
    fun provideSessionDistanceDataSource(
        @ApplicationContext context: Context,
    ): SessionDistanceDataSource = DeviceSessionDistanceDataSource(context)

    @Provides
    fun provideSessionDistanceRepository(source: SessionDistanceDataSource): SessionDistanceRepository =
        SessionDistanceRepositoryImpl(source)
}
