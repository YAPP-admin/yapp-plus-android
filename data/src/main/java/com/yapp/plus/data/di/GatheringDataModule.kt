package com.yapp.plus.data.di

import com.yapp.plus.data.gathering.GatheringDataSource
import com.yapp.plus.data.gathering.GatheringRemoteDataSource
import com.yapp.plus.data.gathering.GatheringRepositoryImpl
import com.yapp.plus.domain.gathering.repository.GatheringRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object GatheringDataModule {
    @Provides
    @Singleton
    fun provideSource(client: HttpClient): GatheringDataSource = GatheringRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideRepository(source: GatheringDataSource): GatheringRepository = GatheringRepositoryImpl(source)
}
