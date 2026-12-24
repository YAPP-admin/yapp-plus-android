package com.yapp.plus.data.di

import android.content.Context
import com.yapp.plus.core.datastore.TeamAttendanceResultDataStore
import com.yapp.plus.data.attendance.TeamAttendanceResultHistoryRepositoryImpl
import com.yapp.plus.domain.attendance.repository.TeamAttendanceResultHistoryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object TeamAttendanceResultDataModule {
    @Provides
    @Singleton
    fun provideHistory(
        @ApplicationContext context: Context,
    ): TeamAttendanceResultHistoryRepository =
        TeamAttendanceResultHistoryRepositoryImpl(
            TeamAttendanceResultDataStore(File(context.noBackupFilesDir, "team-attendance-results")),
        )
}
