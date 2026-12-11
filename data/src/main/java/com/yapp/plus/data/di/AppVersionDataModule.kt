package com.yapp.plus.data.di

import com.yapp.plus.core.network.NetworkClientNames
import com.yapp.plus.data.appversion.AppVersionDataSource
import com.yapp.plus.data.appversion.AppVersionRemoteDataSource
import com.yapp.plus.data.appversion.AppVersionRepositoryImpl
import com.yapp.plus.domain.appversion.repository.AppVersionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
internal object AppVersionDataModule {
    @Provides
    fun provideAppVersionSource(
        @Named(NetworkClientNames.UNAUTHENTICATED) client: HttpClient,
    ): AppVersionDataSource = AppVersionRemoteDataSource(client)

    @Provides
    fun provideAppVersionRepository(source: AppVersionDataSource): AppVersionRepository =
        AppVersionRepositoryImpl(source)
}
