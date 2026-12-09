package com.yapp.plus.core.network.di

import com.yapp.plus.core.network.ApiHttpClientFactory
import com.yapp.plus.core.network.NetworkClientNames
import com.yapp.plus.core.network.auth.TokenPersistence
import com.yapp.plus.core.network.auth.TokenRefresher
import com.yapp.plus.core.network.auth.TokenStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    @Provides
    @Singleton
    fun provideSessionTokenStore(tokenPersistence: TokenPersistence): TokenStore =
        TokenStore(persistence = tokenPersistence)

    @Provides
    @Singleton
    @Named(NetworkClientNames.UNAUTHENTICATED)
    fun provideUnauthenticatedClient(): HttpClient = ApiHttpClientFactory.createUnauthenticated()

    @Provides
    @Singleton
    fun provideApiHttpClient(
        tokenStore: TokenStore,
        tokenRefresher: TokenRefresher,
    ): HttpClient = ApiHttpClientFactory.create(tokenStore, tokenRefresher)

    @Provides
    @Singleton
    @Named(NetworkClientNames.PHOTO_UPLOAD)
    fun providePhotoUploadClient(): HttpClient =
        HttpClient(Android) {
            expectSuccess = true
            followRedirects = false
        }
}
