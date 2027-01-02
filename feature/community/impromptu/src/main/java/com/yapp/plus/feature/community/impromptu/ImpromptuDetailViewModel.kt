package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.result.YappResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

@HiltViewModel
internal class ImpromptuDetailViewModel
    @Inject
    constructor(
        savedState: SavedStateHandle,
        private val repository: ImpromptuRepository,
    ) : BaseViewModel<ImpromptuDetailRouteState, ImpromptuMessage>(ImpromptuDetailRouteState()) {
        private val id = savedState.get<Long>(ID_KEY)?.takeIf { it > 0 }
        private var detailJob: Job? = null
        private var membersJob: Job? = null
        private var photoJob: Job? = null
        private var photoRecoveryAttempted = false
        private var hasResumed = false

        init {
            refresh()
        }

        fun onVisible() {
            if (hasResumed) refresh() else hasResumed = true
        }

        fun refresh() {
            fetchDetail()
            fetchMembers()
        }

        fun fetchDetail() {
            val detailId = id ?: return updateState { restrictedState() }
            detailJob?.cancel()
            photoJob?.cancel()
            photoRecoveryAttempted = false
            detailJob =
                viewModelScope.launch {
                    val result =
                        runRequest(
                            request = { repository.fetchDetail(detailId) },
                            onStart = {
                                it.copy(
                                    isDetailLoading = true,
                                    isDetailFailed = false,
                                    isAccessRevoked = false,
                                )
                            },
                            onSuccess = { state, detail ->
                                state.copy(
                                    detail = detail,
                                    coverUrl = detail.card.thumbnailUrl,
                                    isDetailLoading = false,
                                    isDetailFailed = false,
                                )
                            },
                            onFailure = { state, reason ->
                                if (reason.isAccessRevoked()) {
                                    restrictedState()
                                } else {
                                    state.copy(
                                        detail = null,
                                        coverUrl = null,
                                        isDetailLoading = false,
                                        isDetailFailed = true,
                                    )
                                }
                            },
                        )
                    if (result is YappResult.Failure && result.reason.isAccessRevoked()) {
                        membersJob?.cancel()
                        photoJob?.cancel()
                    }
                    if (result is YappResult.Success && result.value.card.thumbnailUrl == null) {
                        photoRecoveryAttempted = true
                        fetchPhoto(null)
                    }
                }
        }

        fun fetchMembers() {
            if (uiState.value.isAccessRevoked) return
            val detailId = id ?: return updateState { restrictedState() }
            membersJob?.cancel()
            membersJob =
                viewModelScope.launch {
                    val result =
                        runRequest(
                            request = { repository.fetchParticipants(detailId) },
                            onStart = {
                                it.copy(
                                    members = ImpromptuMembersState.Loading,
                                )
                            },
                            onSuccess = { state, people ->
                                state.copy(
                                    members =
                                        ImpromptuMembersState.Content(
                                            participantCount = people.participantCount,
                                            capacity = people.capacity,
                                            members =
                                                people.participants.map {
                                                    ImpromptuMemberUi(
                                                        it,
                                                        null,
                                                    )
                                                },
                                        ),
                                )
                            },
                            onFailure = { state, reason ->
                                if (reason.isAccessRevoked()) {
                                    restrictedState()
                                } else {
                                    state.copy(members = ImpromptuMembersState.Error)
                                }
                            },
                        )
                    if (result is YappResult.Failure && result.reason.isAccessRevoked()) {
                        detailJob?.cancel()
                        photoJob?.cancel()
                    }
                }
        }

        fun photoFailed(url: String?) {
            if (uiState.value.detail == null || url != uiState.value.coverUrl || photoRecoveryAttempted) return
            photoRecoveryAttempted = true
            fetchPhoto(url)
        }

        private fun fetchPhoto(previous: String?) {
            val detailId = id ?: return
            photoJob?.cancel()
            photoJob =
                viewModelScope.launch {
                    val result = repository.fetchThumbnailImage(detailId)
                    coroutineContext.ensureActive()
                    if (uiState.value.coverUrl != previous) return@launch
                    when (result) {
                        is YappResult.Success ->
                            updateState {
                                it.copy(
                                    coverUrl = result.value.url,
                                )
                            }
                        is YappResult.Failure -> handlePhotoFailure(result.reason)
                    }
                }
        }

        private suspend fun handlePhotoFailure(failure: ImpromptuFailure) {
            if (failure.isAccessRevoked()) {
                detailJob?.cancel()
                membersJob?.cancel()
                updateState { restrictedState() }
            } else {
                sendEvent(ImpromptuMessage.PhotoFailed)
            }
        }

        private companion object {
            const val ID_KEY = "id"
        }
    }

private fun restrictedState() =
    ImpromptuDetailRouteState(
        members = ImpromptuMembersState.Error,
        isDetailLoading = false,
        isDetailFailed = true,
        isAccessRevoked = true,
    )

private fun ImpromptuFailure.isAccessRevoked(): Boolean =
    this == ImpromptuFailure.Forbidden ||
        this == ImpromptuFailure.AuthenticationRequired ||
        this == ImpromptuFailure.NotFound
