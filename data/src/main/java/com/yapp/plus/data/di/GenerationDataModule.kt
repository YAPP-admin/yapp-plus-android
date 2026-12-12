package com.yapp.plus.data.di

import com.yapp.plus.data.generation.GenerationDataSource
import com.yapp.plus.data.generation.GenerationRemoteDataSource
import com.yapp.plus.data.generation.GenerationRepositoryImpl
import com.yapp.plus.domain.generation.repository.GenerationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object GenerationDataModule {
    @Provides
    @Singleton
    fun provideGenerationDataSource(client: HttpClient): GenerationDataSource = GenerationRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideGenerationRepository(source: GenerationDataSource): GenerationRepository =
        GenerationRepositoryImpl(source)
}
