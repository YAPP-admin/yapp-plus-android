package com.yapp.plus.feature.community.impromptu.di

import com.yapp.plus.feature.community.impromptu.AndroidImpromptuPhotoReader
import com.yapp.plus.feature.community.impromptu.ImpromptuPhotoReader
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal abstract class ImpromptuFeatureModule {
    @Binds
    abstract fun photoReader(reader: AndroidImpromptuPhotoReader): ImpromptuPhotoReader
}
