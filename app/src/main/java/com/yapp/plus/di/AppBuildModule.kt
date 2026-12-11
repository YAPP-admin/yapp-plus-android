package com.yapp.plus.di

import com.yapp.plus.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
internal object AppBuildModule {
    @Provides
    @Named("installedBuildVersion")
    fun provideInstalledBuildVersion(): Long = BuildConfig.VERSION_CODE.toLong()
}
