package com.yapp.plus.data.di

import com.yapp.plus.data.notice.NoticeDataSource
import com.yapp.plus.data.notice.NoticeRemoteDataSource
import com.yapp.plus.data.notice.NoticeRepositoryImpl
import com.yapp.plus.domain.notice.repository.NoticeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NoticeDataModule {
    @Provides
    @Singleton
    fun provideNoticeSource(client: HttpClient): NoticeDataSource = NoticeRemoteDataSource(client)

    @Provides
    @Singleton
    fun provideNotice(source: NoticeDataSource): NoticeRepository = NoticeRepositoryImpl(source)
}
