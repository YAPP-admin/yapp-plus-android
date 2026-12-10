package com.yapp.plus.data.di

import com.yapp.plus.core.network.NetworkClientNames
import com.yapp.plus.data.settlement.SettlementDataSource
import com.yapp.plus.data.settlement.SettlementRemoteDataSource
import com.yapp.plus.data.settlement.SettlementRepositoryImpl
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object SettlementDataModule {
    @Provides
    @Singleton
    fun provideSettlementDataSource(
        client: HttpClient,
        @Named(NetworkClientNames.PHOTO_UPLOAD) uploadClient: HttpClient,
    ): SettlementDataSource = SettlementRemoteDataSource(client, uploadClient)

    @Provides
    @Singleton
    fun provideSettlementRepository(source: SettlementDataSource): SettlementRepository =
        SettlementRepositoryImpl(source)
}
