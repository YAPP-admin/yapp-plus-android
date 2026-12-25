package com.yapp.plus.feature.home.team.verificationfeed

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

private val photoRecoveryCooldown = Duration.ofMinutes(4)

@HiltViewModel
internal class TeamVerificationFeedViewModel
    @Inject
    constructor(
        private val repository: TeamVerificationsRepository,
    ) : BaseViewModel<AttendanceUiState<TeamVerificationFeed>, Nothing>(AttendanceUiState.Loading) {
        private var request: Job? = null

        private var activeSessionId: Long? = null
        private val attemptedPhotos = mutableMapOf<Long, Instant>()
        private val failedPhotos = mutableSetOf<Long>()
        private val recovering = MutableStateFlow(false)
        val isRecoveringPhotos = recovering.asStateFlow()
        private val refreshing = MutableStateFlow(false)
        val isRefreshing = refreshing.asStateFlow()
        private val revision = MutableStateFlow(0)
        val imageRevision = revision.asStateFlow()

        fun load(sessionId: Long) {
            if (activeSessionId == sessionId) return
            request?.cancel()
            recovering.value = false
            activeSessionId = sessionId
            refresh(sessionId)
        }

        fun refresh(sessionId: Long) {
            if (request?.isActive == true) return
            activeSessionId = sessionId
            attemptedPhotos.clear()
            failedPhotos.clear()
            fetch(sessionId, recoveringPhotos = false)
        }

        fun refreshExpiredPhotos(
            now: Instant = Instant.now(),
            retryOnResume: Boolean = false,
        ) {
            val current = (uiState.value as? AttendanceUiState.Content)?.value ?: return
            val expiredIds =
                current.items
                    .filter {
                        it.image?.expiresAt?.let { expiresAt -> !expiresAt.isAfter(now) } == true
                    }.map { it.photoId }
            val retryIds = if (retryOnResume) (expiredIds + failedPhotos).distinct() else expiredIds
            refreshPhotos(retryIds, now, retryOnResume)
        }

        fun onPhotoUnavailable(
            photoId: Long,
            image: TeamAttendancePhotoImage?,
        ) {
            if (image == null || currentPhoto(photoId) != image) return
            failedPhotos += photoId
            refreshPhotos(listOf(photoId), Instant.now())
        }

        private fun currentPhoto(photoId: Long): TeamAttendancePhotoImage? =
            (uiState.value as? AttendanceUiState.Content)
                ?.value
                ?.items
                ?.firstOrNull { it.photoId == photoId }
                ?.image

        private fun refreshPhotos(
            photoIds: List<Long>,
            now: Instant,
            retryOnResume: Boolean = false,
        ) {
            if (request?.isActive == true) return
            val sessionId = activeSessionId ?: return
            val retryable =
                photoIds.filter { photoId ->
                    retryOnResume ||
                        attemptedPhotos[photoId]?.let { !now.isBefore(it.plus(photoRecoveryCooldown)) } != false
                }
            if (retryable.isEmpty()) return
            val current = (uiState.value as? AttendanceUiState.Content)?.value ?: return
            current.items.forEach { attemptedPhotos[it.photoId] = now }
            recovering.value = true
            fetch(sessionId, recoveringPhotos = true)
        }

        private fun fetch(
            sessionId: Long,
            recoveringPhotos: Boolean,
        ) {
            request =
                launchRequest(
                    request = { repository.fetchFeed(sessionId) },
                    onStart = {
                        if (!recoveringPhotos && it is AttendanceUiState.Content) refreshing.value = true
                        it
                    },
                    onSuccess = { _, value ->
                        refreshing.value = false
                        failedPhotos.clear()
                        revision.value += 1
                        recovering.value = false
                        if (value.items.isEmpty()) {
                            AttendanceUiState.Empty
                        } else {
                            AttendanceUiState.Content(value)
                        }
                    },
                    onFailure = { state, failure ->
                        refreshing.value = false
                        recovering.value = false
                        when {
                            failure == TeamVerificationFailure.NOT_ELIGIBLE -> AttendanceUiState.Inactive
                            recoveringPhotos -> state
                            else -> AttendanceUiState.Error
                        }
                    },
                )
        }
    }
