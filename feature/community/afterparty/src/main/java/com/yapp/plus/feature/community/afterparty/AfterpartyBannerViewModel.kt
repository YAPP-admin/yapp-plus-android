package com.yapp.plus.feature.community.afterparty

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.feature.community.afterparty.model.AfterpartyBannerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
internal class AfterpartyBannerViewModel
    @Inject
    constructor(
        private val repository: AfterpartyRepository,
    ) : BaseViewModel<AfterpartyBannerUiState, Nothing>(AfterpartyBannerUiState()) {
        private var load: Job? = null

        fun refresh() {
            if (load?.isActive == true) return
            load =
                launchRequest(
                    request = ::fetchOpenParty,
                    onStart = { it },
                    onSuccess = { state, party -> state.copy(party = party) },
                    onFailure = { state, _ -> state.copy(party = null) },
                )
        }

        private suspend fun fetchOpenParty(): YappResult<AfterpartySummary?, AfterpartyFailure> =
            when (val result = repository.fetchAfterparties(AfterpartyFilter.OPEN)) {
                is YappResult.Success -> {
                    val now = Instant.now()
                    val party =
                        result.value.items.firstOrNull { now.isBefore(it.schedule.deadline) }
                    YappResult.Success(party)
                }
                is YappResult.Failure -> result
            }
    }
