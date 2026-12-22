package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.repository.GatheringRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class GatheringDetailViewModel
    @Inject
    constructor(
        savedState: SavedStateHandle,
        private val repository: GatheringRepository,
    ) : BaseViewModel<GatheringDetailState, Nothing>(GatheringDetailState()) {
        private val id: Long = checkNotNull(savedState["id"])
        private var participantJob: Job? = null
        private var activityJob: Job? = null

        fun refresh() {
            fetchParticipants()
            fetchActivity()
        }

        fun fetchParticipants() {
            participantJob?.cancel()
            participantJob =
                launchRequest(
                    request = { repository.fetchParticipants(id) },
                    onStart = { it.copy(isLoadingParticipants = true, participantsFailure = null) },
                    onSuccess = {
                        state,
                        value,
                        ->
                        state.copy(
                            participants = value,
                            isLoadingParticipants = false,
                        )
                    },
                    onFailure = { state, reason ->
                        state.copy(
                            participants = null,
                            isLoadingParticipants = false,
                            participantsFailure = reason,
                        )
                    },
                )
        }

        fun fetchActivity() {
            activityJob?.cancel()
            requestActivity(null)
        }

        fun more() {
            if (activityJob?.isActive == true || uiState.value.activity.isLoading) return
            requestActivity(uiState.value.activity.nextCursor ?: return)
        }

        private fun requestActivity(cursor: String?) {
            activityJob =
                launchRequest(
                    request = { repository.fetchActivity(id, cursor) },
                    onStart = {
                        it.copy(
                            activity =
                                it.activity.copy(
                                    isLoading = true,
                                    failure = null,
                                ),
                        )
                    },
                    onSuccess = { state, value ->
                        state.copy(
                            weeks = if (cursor == null) value.weeks else state.weeks,
                            canWrite = value.canWrite,
                            activity =
                                state.activity.loaded(
                                    value.posts,
                                    cursor,
                                    value.nextCursor,
                                ) { it.id },
                        )
                    },
                    onFailure = { state, reason ->
                        state.copy(
                            canWrite = false,
                            weeks =
                                if (reason == GatheringFailure.Forbidden || reason == GatheringFailure.NotFound) {
                                    emptyList()
                                } else {
                                    state.weeks
                                },
                            activity = state.activity.failed(reason),
                        )
                    },
                )
        }
    }
