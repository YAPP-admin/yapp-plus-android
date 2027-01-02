package com.yapp.plus.data.di

import com.yapp.plus.core.network.NetworkClientNames
import com.yapp.plus.data.impromptu.ImpromptuDataSource
import com.yapp.plus.data.impromptu.ImpromptuEditRepositoryImpl
import com.yapp.plus.data.impromptu.ImpromptuParticipationDataSource
import com.yapp.plus.data.impromptu.ImpromptuParticipationRemoteDataSource
import com.yapp.plus.data.impromptu.ImpromptuParticipationRepositoryImpl
import com.yapp.plus.data.impromptu.ImpromptuRemoteDataSource
import com.yapp.plus.data.impromptu.ImpromptuRepositoryImpl
import com.yapp.plus.domain.impromptu.repository.ImpromptuEditRepository
import com.yapp.plus.domain.impromptu.repository.ImpromptuParticipationRepository
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import java.time.Clock
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ImpromptuDataModule {
    @Provides
    @Singleton
    fun provideParticipationDataSource(client: HttpClient): ImpromptuParticipationDataSource =
        ImpromptuParticipationRemoteDataSource(client)

    @Provides
    @Singleton
    fun participation(source: ImpromptuParticipationDataSource): ImpromptuParticipationRepository =
        ImpromptuParticipationRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideImpromptuDataSource(
        client: HttpClient,
        @Named(NetworkClientNames.PHOTO_UPLOAD) uploadClient: HttpClient,
    ): ImpromptuDataSource = ImpromptuRemoteDataSource(client = client, uploadClient = uploadClient)

    @Provides
    @Singleton
    fun provideEditRepository(source: ImpromptuDataSource): ImpromptuEditRepository =
        ImpromptuEditRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideImpromptuRepository(source: ImpromptuDataSource): ImpromptuRepository {
        val clock = Clock.systemUTC()
        return ImpromptuRepositoryImpl(source, clock)
    }
}
