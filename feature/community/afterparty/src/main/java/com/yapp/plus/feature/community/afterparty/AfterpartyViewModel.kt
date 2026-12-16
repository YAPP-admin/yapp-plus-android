package com.yapp.plus.feature.community.afterparty

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.pagination.CursorPageState
import com.yapp.plus.core.ui.pagination.mergePage
import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import com.yapp.plus.domain.settlement.repository.fetchOwnerSummaries
import com.yapp.plus.feature.community.afterparty.model.AfterpartyEvent
import com.yapp.plus.feature.community.afterparty.model.AfterpartyScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
        private var detailLoad: Job? = null
        private var attendeeLoad: Job? = null
        private var settlementLoad: Job? = null

        suspend fun onSettlementCreated(recipientCount: Int) {
            sendEvent(AfterpartyEvent.SettlementCreated(recipientCount))
        }

        fun load(id: Long) {
            if (uiState.value.submitting) return
            detailLoad?.cancel()
            detailLoad = viewModelScope.launch { fetchDetail(id) }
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
            detailLoad?.cancel()
            updateState { it.copy(submitting = true, failure = null) }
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
            val result =
                runRequest(
                    request = { afterpartyRepository.updateResponse(detail.id, response) },
                    onSuccess = { state, acceptedResponse ->
                        state.copy(detail = YappResult.Success(detail.copy(response = acceptedResponse)))
                    },
                    onFailure = { state, reason -> state.copy(failure = reason) },
                )
            if (result is YappResult.Success) {
                sendEvent(AfterpartyEvent.VoteSubmitted(result.value))
            }
        }

        private suspend fun fetchDetail(id: Long) {
            attendeeLoad?.cancel()
            settlementLoad?.cancel()
            updateState {
                it.copy(
                    attendeePage = CursorPageState(isLoading = true),
                    settlementPage = CursorPageState(isLoading = true),
                )
            }
            val result =
                runRequest(
                    request = { afterpartyRepository.fetchAfterparty(id) },
                    onSuccess = { state, detail ->
                        state.copy(detail = YappResult.Success(detail))
                    },
                    onFailure = { state, reason -> detailFailureState(state, id, reason) },
                )
            val detail = result.valueOrNull()
            if (detail == null) {
                updateState { it.copy(attendeePage = CursorPageState(), settlementPage = CursorPageState()) }
                return
            }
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
                        !detail.canShowSettlementScreen(Instant.now())
                if (!canShowAttendees) {
                    updateState { it.copy(attendees = null, attendeePage = CursorPageState()) }
                }
                val roster = async { if (canShowAttendees) fetchAttendees(detail.id) }
                fetchSettlements(detail.id)
                roster.await()
            }

        fun loadMoreAttendees() {
            val state = uiState.value
            val id = state.detail.valueOrNull()?.id ?: return
            val cursor = state.attendeePage.nextCursor ?: return
            if (!state.attendeePage.canLoad) return
            updateState { it.copy(attendeePage = it.attendeePage.copy(isLoading = true)) }
            attendeeLoad = viewModelScope.launch { fetchAttendees(id, cursor) }
        }

        fun loadMoreSettlements() {
            val state = uiState.value
            val id = state.detail.valueOrNull()?.id ?: return
            val cursor = state.settlementPage.nextCursor ?: return
            if (!state.settlementPage.canLoad) return
            updateState { it.copy(settlementPage = it.settlementPage.copy(isLoading = true)) }
            settlementLoad = viewModelScope.launch { fetchSettlements(id, cursor) }
        }

        private suspend fun fetchAttendees(
            id: Long,
            cursor: String? = null,
        ) {
            runRequest(
                request = { afterpartyRepository.fetchAttendees(id, cursor) },
                onSuccess = { state, page ->
                    val previous = if (cursor == null) emptyList() else state.attendees.valueOrNull().orEmpty()
                    state.copy(
                        attendees = YappResult.Success(mergePage(previous, page.items) { it.recipientId }),
                        attendeePage = state.attendeePage.success(cursor, page.nextCursor),
                    )
                },
                onFailure = { state, reason ->
                    if (cursor == null) {
                        state.copy(attendees = YappResult.Failure(reason), attendeePage = CursorPageState())
                    } else {
                        state.copy(attendeePage = state.attendeePage.failure())
                    }
                },
            )
        }

        private suspend fun fetchSettlements(
            id: Long,
            cursor: String? = null,
        ) {
            val result =
                runRequest(
                    request = { settlementRepository.fetchSettlements(id, cursor) },
                    onSuccess = { state, page ->
                        val previous = if (cursor == null) emptyList() else state.settlements.valueOrNull().orEmpty()
                        state.copy(
                            settlements = YappResult.Success(mergePage(previous, page.items) { it.id }),
                            settlementPage =
                                state.settlementPage
                                    .success(
                                        cursor,
                                        page.nextCursor,
                                    ).copy(isLoading = true),
                            ownerSummaries = if (cursor == null) emptyMap() else state.ownerSummaries,
                        )
                    },
                    onFailure = { state, reason ->
                        if (cursor == null) {
                            state.copy(
                                settlements = YappResult.Failure(reason),
                                settlementPage = CursorPageState(),
                                ownerSummaries = emptyMap(),
                            )
                        } else {
                            state.copy(settlementPage = state.settlementPage.failure())
                        }
                    },
                )
            val page = result.valueOrNull() ?: return
            val summaries = settlementRepository.fetchOwnerSummaries(id, page.items)
            updateState {
                it.copy(
                    ownerSummaries = it.ownerSummaries + summaries,
                    settlementPage = it.settlementPage.copy(isLoading = false),
                )
            }
        }
    }
