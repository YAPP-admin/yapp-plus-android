package com.yapp.plus.data.di

import android.content.Context
import com.yapp.plus.core.network.NetworkClientNames
import com.yapp.plus.core.network.auth.TokenPersistence
import com.yapp.plus.core.network.auth.TokenRefresher
import com.yapp.plus.core.network.auth.TokenStore
import com.yapp.plus.data.auth.datasource.auth.AuthDataSource
import com.yapp.plus.data.auth.datasource.auth.AuthRemoteDataSource
import com.yapp.plus.data.auth.datasource.session.SessionProfileDataSource
import com.yapp.plus.data.auth.datasource.session.SessionTokenLocalDataSource
import com.yapp.plus.data.auth.datasource.session.SessionTokenRemoteDataSource
import com.yapp.plus.data.auth.repository.AuthRepositoryImpl
import com.yapp.plus.domain.auth.repository.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Named
import javax.inject.Singleton
import com.yapp.plus.core.network.BuildConfig as NetworkBuildConfig

@Module
@InstallIn(SingletonComponent::class)
internal object AuthDataModule {
    @Provides
    @Singleton
    fun provideSessionLocalDataSource(
        @ApplicationContext context: Context,
    ): SessionTokenLocalDataSource =
        SessionTokenLocalDataSource(
            context = context,
            namespace = NetworkBuildConfig.API_BASE_URL,
        )

    @Provides
    fun provideSessionPersistence(source: SessionTokenLocalDataSource): TokenPersistence = source

    @Provides
    fun provideProfileSource(source: SessionTokenLocalDataSource): SessionProfileDataSource = source

    @Provides
    @Singleton
    fun provideSessionTokenRefresher(
        @Named(NetworkClientNames.UNAUTHENTICATED) httpClient: HttpClient,
    ): TokenRefresher = SessionTokenRemoteDataSource(httpClient)

    @Provides
    @Singleton
    fun provideAuthDataSource(
        @Named(NetworkClientNames.UNAUTHENTICATED) unauthenticatedClient: HttpClient,
        authenticatedClient: HttpClient,
    ): AuthDataSource =
        AuthRemoteDataSource(
            unauthenticatedClient = unauthenticatedClient,
            authenticatedClient = authenticatedClient,
        )

    @Provides
    @Singleton
    fun provideAuthRepository(
        dataSource: AuthDataSource,
        tokenStore: TokenStore,
        profileSource: SessionProfileDataSource,
    ): AuthRepository = AuthRepositoryImpl(dataSource, tokenStore, profileSource)
}
