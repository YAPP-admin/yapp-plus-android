package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.repository.GatheringRepository
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import com.yapp.plus.domain.result.YappResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class GatheringPostViewModel
    @Inject
    constructor(
        savedState: SavedStateHandle,
        private val repository: GatheringRepository,
        private val profile: UserProfileReadRepository,
    ) : BaseViewModel<GatheringPostState, Nothing>(GatheringPostState()) {
        private val id: Long = checkNotNull(savedState["id"])
        private val postId: Long = checkNotNull(savedState["postId"])
        private var postJob: Job? = null
        private var commentsJob: Job? = null
        private var permissionJob: Job? = null
        private var actionJob: Job? = null

        fun refresh() {
            fetchPost()
            fetchComments()
            fetchPermission()
        }

        fun fetchPost() {
            if (uiState.value.isDeleted || uiState.value.isChangingLike || uiState.value.isDeleting) return
            postJob?.cancel()
            postJob =
                launchRequest(
                    request = { repository.fetchPost(id, postId) },
                    onStart = { it.copy(isLoading = true, failure = null, actionFailure = null) },
                    onSuccess = {
                        state,
                        post,
                        ->
                        if (state.failure.hidesContent()) {
                            state.copy(isLoading = false)
                        } else {
                            state.copy(post = post, isLoading = false, imageFailure = false)
                        }
                    },
                    onFailure = { state, reason ->
                        state.copy(
                            post = null,
                            isLoading = false,
                            failure = reason,
                            canWrite = false,
                            comments =
                                if (reason.hidesContent()) {
                                    GatheringPageState()
                                } else {
                                    state.comments
                                },
                        )
                    },
                )
        }

        private fun fetchPermission() {
            permissionJob?.cancel()
            updateState { it.copy(canWrite = false, userId = null) }
            permissionJob =
                viewModelScope.launch {
                    val userId =
                        try {
                            profile.fetchProfile().userId
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            null
                        }
                    ensureActive()
                    updateState { it.copy(userId = userId) }
                    when (val activity = repository.fetchActivity(id)) {
                        is YappResult.Success -> {
                            ensureActive()
                            updateState { it.copy(canWrite = activity.value.canWrite && !it.failure.hidesContent()) }
                        }
                        is YappResult.Failure -> Unit
                    }
                }
        }

        fun fetchComments() {
            commentsJob?.cancel()
            requestComments(null)
        }

        fun moreComments() {
            if (commentsJob?.isActive == true || uiState.value.comments.isLoading) return
            requestComments(uiState.value.comments.nextCursor ?: return)
        }

        private fun requestComments(cursor: String?) {
            if (uiState.value.isDeleted) return
            commentsJob =
                launchRequest(
                    request = { repository.fetchComments(id, postId, cursor) },
                    onStart = {
                        it.copy(
                            comments =
                                it.comments.copy(
                                    isLoading = true,
                                    failure = null,
                                ),
                        )
                    },
                    onSuccess = {
                        state,
                        value,
                        ->
                        state.copy(
                            comments =
                                state.comments.loaded(
                                    value.items,
                                    cursor,
                                    value.nextCursor,
                                ) { it.id },
                        )
                    },
                    onFailure = {
                        state,
                        reason,
                        ->
                        state.copy(
                            comments = state.comments.failed(reason),
                            post = state.post.takeUnless { reason.hidesContent() },
                            failure = if (reason.hidesContent()) reason else state.failure,
                            canWrite = state.canWrite && !reason.hidesContent(),
                        )
                    },
                )
        }

        fun changeLike() {
            val state = uiState.value
            val post = state.post ?: return
            if (actionJob?.isActive == true ||
                state.isChangingLike ||
                state.isDeleting ||
                state.isLoading ||
                state.isDeleted
            ) {
                return
            }
            actionJob =
                launchRequest(
                    request = { repository.changeLike(id, postId, !post.isLikedByMe) },
                    onStart = { it.copy(isChangingLike = true, actionFailure = null) },
                    onSuccess = { current, value ->
                        current.copy(
                            post =
                                current.post?.copy(
                                    isLikedByMe = value.isLikedByMe,
                                    likeCount = value.likeCount,
                                ),
                            isChangingLike = false,
                        )
                    },
                    onFailure = { current, reason ->
                        current.copy(
                            isChangingLike = false,
                            actionFailure = reason,
                            failure = if (reason.hidesContent()) reason else current.failure,
                            post = current.post.takeUnless { reason.hidesContent() },
                            comments = if (reason.hidesContent()) GatheringPageState() else current.comments,
                        )
                    },
                )
        }

        fun deletePost() {
            val state = uiState.value
            if (actionJob?.isActive == true ||
                !state.canDelete ||
                state.isDeleting ||
                state.isChangingLike ||
                state.isLoading
            ) {
                return
            }
            postJob?.cancel()
            commentsJob?.cancel()
            permissionJob?.cancel()
            actionJob =
                launchRequest(
                    request = { repository.deletePost(id, postId) },
                    onStart = {
                        it.copy(
                            isDeleting = true,
                            comments = it.comments.copy(isLoading = false),
                            actionFailure = null,
                        )
                    },
                    onSuccess = { current, _ ->
                        current.copy(
                            post = null,
                            comments = GatheringPageState(),
                            isDeleting = false,
                            isDeleted = true,
                        )
                    },
                    onFailure = { current, reason ->
                        current.copy(
                            isDeleting = false,
                            actionFailure = reason,
                            canWrite = false,
                            post = current.post.takeUnless { reason.hidesContent() },
                            failure = if (reason.hidesContent()) reason else current.failure,
                        )
                    },
                )
        }

        fun imageFailed() {
            if (uiState.value.imageReloads == 0) {
                updateState { it.copy(imageReloads = 1) }
                fetchPost()
            } else {
                updateState { it.copy(imageFailure = true) }
            }
        }

        fun retryImage() {
            updateState { it.copy(imageReloads = 0, imageFailure = false) }
            fetchPost()
        }
    }

private fun GatheringFailure?.hidesContent(): Boolean =
    this == GatheringFailure.Forbidden || this == GatheringFailure.NotFound
