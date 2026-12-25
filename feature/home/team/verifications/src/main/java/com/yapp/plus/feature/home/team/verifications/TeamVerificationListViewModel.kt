package com.yapp.plus.feature.home.team.verifications

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import com.yapp.plus.feature.home.team.verifications.model.TeamVerificationListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

private val photoRecoveryCooldown = Duration.ofMinutes(4)

@HiltViewModel
internal class TeamVerificationListViewModel
    @Inject
    constructor(
        private val repository: TeamVerificationsRepository,
        private val scheduleRepository: SessionScheduleRepository,
    ) : BaseViewModel<AttendanceUiState<TeamVerificationListUiState>, Nothing>(AttendanceUiState.Loading) {
        private var request: Job? = null
        private var generationId: Long? = null

        private val attemptedPhotos = mutableMapOf<Long, Instant>()
        private val failedPhotos = mutableSetOf<Long>()
        private val recovering = MutableStateFlow(false)
        val isRecoveringPhotos = recovering.asStateFlow()
        private val refreshing = MutableStateFlow(false)
        val isRefreshing = refreshing.asStateFlow()
        private val revision = MutableStateFlow(0)
        val imageRevision = revision.asStateFlow()

        init {
            refresh()
        }

        fun refreshExpiredPhotos(
            now: Instant = Instant.now(),
            retryOnResume: Boolean = false,
        ) {
            val current = (uiState.value as? AttendanceUiState.Content)?.value ?: return
            val expiredIds =
                current.sessions
                    .flatMap { it.photos }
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
                ?.sessions
                ?.asSequence()
                ?.flatMap { it.photos.asSequence() }
                ?.firstOrNull { it.photoId == photoId }
                ?.image

        private fun refreshPhotos(
            photoIds: List<Long>,
            now: Instant,
            retryOnResume: Boolean = false,
        ) {
            if (request?.isActive == true) return
            val current = (uiState.value as? AttendanceUiState.Content)?.value ?: return
            val id = generationId ?: return
            val retryable =
                photoIds.filter { photoId ->
                    retryOnResume ||
                        attemptedPhotos[photoId]?.let { !now.isBefore(it.plus(photoRecoveryCooldown)) } != false
                }
            if (retryable.isEmpty()) return
            current.sessions.flatMap { it.photos }.forEach { attemptedPhotos[it.photoId] = now }
            recovering.value = true
            request =
                launchRequest(
                    request = { repository.fetchSessions(id) },
                    onStart = { it },
                    onSuccess = { _, sessions ->
                        failedPhotos.clear()
                        revision.value += 1
                        recovering.value = false
                        AttendanceUiState.Content(current.copy(sessions = sessions))
                    },
                    onFailure = { state, failure ->
                        recovering.value = false
                        if (failure == TeamVerificationFailure.NOT_ELIGIBLE) AttendanceUiState.Inactive else state
                    },
                )
        }

        fun refresh() {
            if (request?.isActive == true) return
            attemptedPhotos.clear()
            failedPhotos.clear()
            request =
                launchRequest(
                    request = ::fetch,
                    onStart = {
                        if (it is AttendanceUiState.Content) refreshing.value = true
                        it
                    },
                    onSuccess = { _, value ->
                        refreshing.value = false
                        revision.value += 1
                        if (value.progress == null && value.sessions.isEmpty()) {
                            AttendanceUiState.Empty
                        } else {
                            AttendanceUiState.Content(value)
                        }
                    },
                    onFailure = { _, failure ->
                        refreshing.value = false
                        if (failure == TeamVerificationFailure.NOT_ELIGIBLE) {
                            AttendanceUiState.Inactive
                        } else {
                            AttendanceUiState.Error
                        }
                    },
                )
        }

        private suspend fun fetch(): YappResult<TeamVerificationListUiState, TeamVerificationFailure> {
            val generation = scheduleRepository.fetchCurrentGenerationSchedule()
            if (generation is YappResult.Failure) {
                return YappResult.Failure(
                    if (generation.reason == ScheduleFailure.NoActiveGeneration) {
                        TeamVerificationFailure.NOT_ELIGIBLE
                    } else {
                        TeamVerificationFailure.UNAVAILABLE
                    },
                )
            }
            check(generation is YappResult.Success)
            val progress = repository.fetchCurrentWeekProgress()
            if (progress is YappResult.Failure) return progress
            val sessions = repository.fetchSessions(generation.value.generationId)
            if (sessions is YappResult.Failure) return sessions
            generationId = generation.value.generationId
            return YappResult.Success(
                TeamVerificationListUiState(
                    progress = (progress as YappResult.Success).value,
                    sessions = (sessions as YappResult.Success).value,
                ),
            )
        }
    }
