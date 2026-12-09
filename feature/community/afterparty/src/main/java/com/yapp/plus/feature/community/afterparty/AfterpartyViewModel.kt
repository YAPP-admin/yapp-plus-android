package com.yapp.plus.feature.community.afterparty

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.afterparty.AfterpartyDetail
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyRepository
import com.yapp.plus.domain.afterparty.AfterpartyResponse
import com.yapp.plus.domain.afterparty.SettlementRepository
import com.yapp.plus.domain.afterparty.fetchOwnerSummaries
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.feature.community.afterparty.model.AfterpartyEvent
import com.yapp.plus.feature.community.afterparty.model.AfterpartyScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
internal class AfterpartyViewModel
    @Inject
    constructor(
        private val afterpartyRepository: AfterpartyRepository,
        private val settlementRepository: SettlementRepository,
    ) : BaseViewModel<AfterpartyScreenState, AfterpartyEvent>(AfterpartyScreenState()) {
        suspend fun onSettlementCreated(recipientCount: Int) {
            sendEvent(AfterpartyEvent.SettlementCreated(recipientCount))
        }

        fun dismissVoteConfirmation() {
            updateState { it.copy(voteConfirmation = null) }
        }

        fun load(id: Long) {
            viewModelScope.launch { fetchDetail(id) }
        }

        fun vote(
            response: AfterpartyResponse,
            now: Instant = Instant.now(),
        ) {
            val detail = uiState.value.detail.valueOrNull() ?: return
            if (uiState.value.submitting || response == AfterpartyResponse.UNANSWERED) return
            if (!detail.canVote(now)) {
                updateState { it.copy(failure = AfterpartyFailure.VotingClosed) }
                load(detail.id)
                return
            }
            updateState { it.copy(submitting = true, failure = null, voteConfirmation = null) }
            viewModelScope.launch {
                try {
                    submitVote(detail, response)
                    fetchDetail(detail.id)
                } finally {
                    updateState { it.copy(submitting = false) }
                }
            }
        }

        private suspend fun submitVote(
            detail: AfterpartyDetail,
            response: AfterpartyResponse,
        ) {
            runRequest(
                request = { afterpartyRepository.updateResponse(detail.id, response) },
                onSuccess = { state, acceptedResponse ->
                    state.copy(
                        detail = YappResult.Success(detail.copy(response = acceptedResponse)),
                        voteConfirmation = acceptedResponse,
                    )
                },
                onFailure = { state, reason -> state.copy(failure = reason) },
            )
        }

        private suspend fun fetchDetail(id: Long) {
            val result =
                runRequest(
                    request = { afterpartyRepository.fetchAfterparty(id) },
                    onSuccess = { state, detail ->
                        state.copy(detail = YappResult.Success(detail))
                    },
                    onFailure = { state, reason -> detailFailureState(state, id, reason) },
                )
            val detail = result.valueOrNull() ?: return
            fetchRelatedData(detail)
        }

        private fun detailFailureState(
            state: AfterpartyScreenState,
            id: Long,
            reason: AfterpartyFailure,
        ): AfterpartyScreenState =
            if (state.detail.valueOrNull()?.id == id && reason == AfterpartyFailure.Unavailable) {
                state.copy(failure = state.failure ?: reason)
            } else {
                state.copy(detail = YappResult.Failure(reason))
            }

        private suspend fun fetchRelatedData(detail: AfterpartyDetail) =
            coroutineScope {
                val canShowAttendees =
                    detail.response != AfterpartyResponse.UNANSWERED &&
                        !detail.canShowSettlements(Instant.now())
                if (!canShowAttendees) {
                    updateState { it.copy(attendees = null) }
                }
                val roster = async { if (canShowAttendees) fetchAttendees(detail.id) }
                fetchSettlements(detail.id)
                roster.await()
            }

        private suspend fun fetchAttendees(id: Long) {
            runRequest(
                request = { afterpartyRepository.fetchAllAttendees(id) },
                onSuccess = { state, people -> state.copy(attendees = YappResult.Success(people)) },
                onFailure = { state, reason -> state.copy(attendees = YappResult.Failure(reason)) },
            )
        }

        private suspend fun fetchSettlements(id: Long) {
            val rows =
                runRequest(
                    request = { settlementRepository.fetchAllSettlements(id) },
                    onSuccess = { state, items ->
                        state.copy(settlements = YappResult.Success(items))
                    },
                    onFailure = { state, reason ->
                        state.copy(settlements = YappResult.Failure(reason))
                    },
                )
            val summaries =
                settlementRepository.fetchOwnerSummaries(id, rows.valueOrNull().orEmpty())
            updateState { it.copy(ownerSummaries = summaries) }
        }
    }
