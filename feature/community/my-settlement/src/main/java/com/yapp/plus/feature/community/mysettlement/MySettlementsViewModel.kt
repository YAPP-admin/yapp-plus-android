package com.yapp.plus.feature.community.mysettlement

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.usecase.FetchMySettlementsUseCase
import com.yapp.plus.feature.community.mysettlement.model.MySettlementsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class MySettlementsViewModel
    @Inject
    constructor(
        private val fetchMySettlements: FetchMySettlementsUseCase,
    ) : BaseViewModel<MySettlementsUiState, Nothing>(MySettlementsUiState()) {
        private var load: Job? = null

        fun refresh() {
            if (load?.isActive == true) return
            load =
                launchRequest(
                    request = { fetchMySettlements() },
                    onStart = { it },
                    onSuccess = { state, rows -> state.copy(result = YappResult.Success(rows)) },
                    onFailure = { state, reason -> state.copy(result = YappResult.Failure(reason)) },
                )
        }
    }
