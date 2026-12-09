package com.yapp.plus.feature.community.mysettlement.di

import com.yapp.plus.domain.afterparty.AfterpartyRepository
import com.yapp.plus.domain.afterparty.FetchMySettlementsUseCase
import com.yapp.plus.domain.afterparty.SettlementRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object MySettlementsModule {
    @Provides
    fun provideFetchMySettlementsUseCase(
        afterpartyRepository: AfterpartyRepository,
        settlementRepository: SettlementRepository,
    ): FetchMySettlementsUseCase = FetchMySettlementsUseCase(afterpartyRepository, settlementRepository)
}
