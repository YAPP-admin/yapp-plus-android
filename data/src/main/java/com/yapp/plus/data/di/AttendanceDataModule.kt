package com.yapp.plus.data.di

import com.yapp.plus.data.attendance.AttendanceDataSource
import com.yapp.plus.data.attendance.AttendanceRemoteDataSource
import com.yapp.plus.data.attendance.AttendanceRepositoryImpl
import com.yapp.plus.data.attendance.read.AttendanceReadDataSource
import com.yapp.plus.data.attendance.read.AttendanceReadRemoteDataSource
import com.yapp.plus.data.attendance.read.AttendanceReadRepositoryImpl
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository
import com.yapp.plus.domain.attendance.repository.AttendanceRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AttendanceDataModule {
    @Provides
    @Singleton
    fun provideAttendanceDataSource(client: HttpClient): AttendanceDataSource =
        AttendanceRemoteDataSource(httpClient = client)

    @Provides
    @Singleton
    fun provideAttendance(dataSource: AttendanceDataSource): AttendanceRepository =
        AttendanceRepositoryImpl(dataSource = dataSource)

    @Provides
    @Singleton
    fun provideAttendanceReadDataSource(client: HttpClient): AttendanceReadDataSource =
        AttendanceReadRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideAttendanceRead(source: AttendanceReadDataSource): AttendanceReadRepository =
        AttendanceReadRepositoryImpl(source)
}
