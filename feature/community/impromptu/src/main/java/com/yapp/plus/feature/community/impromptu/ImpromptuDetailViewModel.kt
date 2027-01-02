package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipationFailure
import com.yapp.plus.domain.impromptu.repository.ImpromptuParticipationRepository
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
        private val participation: ImpromptuParticipationRepository,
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
            if (uiState.value.isChanging) return
            fetchDetail()
            fetchMembers()
        }

        fun fetchDetail() {
            if (uiState.value.isChanging) return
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
                                    pendingAction = null,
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
            if (uiState.value.isChanging || uiState.value.isAccessRevoked) return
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
                                    pendingAction = null,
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

        fun requestAction(action: ImpromptuDetailAction) {
            if (!canPerform(action)) return
            updateState { it.copy(pendingAction = action) }
        }

        fun dismissAction() {
            updateState { it.copy(pendingAction = null) }
        }

        fun confirmAction() {
            val action = uiState.value.pendingAction ?: return
            val detailId = id ?: return
            if (!canPerform(action)) {
                dismissAction()
                return
            }
            detailJob?.cancel()
            membersJob?.cancel()
            photoJob?.cancel()
            updateState {
                it.copy(
                    pendingAction = null,
                    isChanging = true,
                    detail = it.detail?.copy(openChatUrl = null),
                )
            }
            viewModelScope.launch {
                val result =
                    when (action) {
                        ImpromptuDetailAction.Join -> participation.join(detailId)
                        ImpromptuDetailAction.Cancel -> participation.cancelParticipation(detailId)
                    }
                coroutineContext.ensureActive()
                val message =
                    when (result) {
                        is YappResult.Success ->
                            if (action == ImpromptuDetailAction.Join) {
                                ImpromptuMessage.Joined
                            } else {
                                ImpromptuMessage.Cancelled
                            }
                        is YappResult.Failure -> result.reason.toMessage()
                    }
                updateState {
                    if (result is YappResult.Failure && result.reason.isAccessRevoked()) {
                        restrictedState()
                    } else {
                        it.copy(
                            isChanging = false,
                            isDetailLoading = true,
                            members = ImpromptuMembersState.Loading,
                        )
                    }
                }
                refresh()
                sendEvent(message)
            }
        }

        fun photoFailed(url: String?) {
            val state = uiState.value
            if (state.isChanging || state.detail == null || url != state.coverUrl || photoRecoveryAttempted) return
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

        private fun canPerform(action: ImpromptuDetailAction): Boolean {
            val state = uiState.value.screen as? ImpromptuDetailState.Content ?: return false
            return state.action == action && state.isActionEnabled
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

private fun ImpromptuParticipationFailure.isAccessRevoked(): Boolean =
    this == ImpromptuParticipationFailure.Forbidden ||
        this == ImpromptuParticipationFailure.AuthenticationRequired ||
        this == ImpromptuParticipationFailure.NotFound

private fun ImpromptuParticipationFailure.toMessage(): ImpromptuMessage =
    when (this) {
        ImpromptuParticipationFailure.RecruitmentClosed -> ImpromptuMessage.RecruitmentClosed
        ImpromptuParticipationFailure.AuthenticationRequired,
        ImpromptuParticipationFailure.Forbidden,
        -> ImpromptuMessage.Forbidden
        else -> ImpromptuMessage.RequestFailed
    }
