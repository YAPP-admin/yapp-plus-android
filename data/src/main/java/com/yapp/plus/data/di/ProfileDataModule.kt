package com.yapp.plus.data.di

import com.yapp.plus.data.auth.datasource.session.SessionProfileDataSource
import com.yapp.plus.data.auth.repository.UserProfileRepositoryImpl
import com.yapp.plus.data.profile.UserProfileDataSource
import com.yapp.plus.data.profile.UserProfileReadRepositoryImpl
import com.yapp.plus.data.profile.UserProfileRemoteDataSource
import com.yapp.plus.domain.auth.repository.UserProfileRepository
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ProfileDataModule {
    @Provides
    fun provideUserProfileRepository(source: SessionProfileDataSource): UserProfileRepository =
        UserProfileRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideUserProfileSource(client: HttpClient): UserProfileDataSource = UserProfileRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideUserProfileReadRepository(source: UserProfileDataSource): UserProfileReadRepository =
        UserProfileReadRepositoryImpl(source)
}
