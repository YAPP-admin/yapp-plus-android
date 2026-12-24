package com.yapp.plus.data.di

import com.yapp.plus.core.network.NetworkClientNames
import com.yapp.plus.data.attendance.team.TeamAttendanceReadDataSource
import com.yapp.plus.data.attendance.team.TeamAttendanceReadRemoteDataSource
import com.yapp.plus.data.attendance.team.TeamAttendanceReadRepositoryImpl
import com.yapp.plus.data.attendance.team.TeamAttendanceRepositoryImpl
import com.yapp.plus.data.attendance.team.TeamPhotoDataSource
import com.yapp.plus.data.attendance.team.TeamPhotoRemoteDataSource
import com.yapp.plus.data.attendance.team.TeamVerificationsDataSource
import com.yapp.plus.data.attendance.team.TeamVerificationsRemoteDataSource
import com.yapp.plus.data.attendance.team.TeamVerificationsRepositoryImpl
import com.yapp.plus.domain.attendance.repository.TeamAttendanceReadRepository
import com.yapp.plus.domain.attendance.repository.TeamAttendanceRepository
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object TeamAttendanceDataModule {
    @Provides
    @Singleton
    fun provideTeamPhotoSource(
        client: HttpClient,
        @Named(NetworkClientNames.PHOTO_UPLOAD) uploadClient: HttpClient,
    ): TeamPhotoDataSource = TeamPhotoRemoteDataSource(client, uploadClient)

    @Provides
    @Singleton
    fun provideTeamAttendanceRepository(source: TeamPhotoDataSource): TeamAttendanceRepository =
        TeamAttendanceRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideTeamAttendanceReadDataSource(client: HttpClient): TeamAttendanceReadDataSource =
        TeamAttendanceReadRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideTeamAttendanceRead(source: TeamAttendanceReadDataSource): TeamAttendanceReadRepository =
        TeamAttendanceReadRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideTeamVerificationsDataSource(client: HttpClient): TeamVerificationsDataSource =
        TeamVerificationsRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideTeamVerificationsRepository(source: TeamVerificationsDataSource): TeamVerificationsRepository =
        TeamVerificationsRepositoryImpl(source)
}
