package com.yapp.plus.data.di

import com.yapp.plus.data.afterparty.AfterpartyDataSource
import com.yapp.plus.data.afterparty.AfterpartyRemoteDataSource
import com.yapp.plus.data.afterparty.AfterpartyRepositoryImpl
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AfterpartyDataModule {
    @Provides
    @Singleton
    fun provideAfterpartyDataSource(client: HttpClient): AfterpartyDataSource = AfterpartyRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideAfterpartyRepository(source: AfterpartyDataSource): AfterpartyRepository =
        AfterpartyRepositoryImpl(source)
}
