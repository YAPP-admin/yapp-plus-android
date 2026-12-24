package com.yapp.plus.feature.home.team.verifications

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import com.yapp.plus.feature.home.team.verifications.model.TeamVerificationListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
internal class TeamVerificationListViewModel
    @Inject
    constructor(
        private val repository: TeamVerificationsRepository,
        private val scheduleRepository: SessionScheduleRepository,
    ) : BaseViewModel<AttendanceUiState<TeamVerificationListUiState>, Nothing>(AttendanceUiState.Loading) {
        private var request: Job? = null
        private var generationId: Long? = null

        init {
            refresh()
        }

        fun refreshExpiredPhotos(now: Instant = Instant.now()) {
            if (request?.isActive == true) return
            val current = (uiState.value as? AttendanceUiState.Content)?.value ?: return
            val id = generationId ?: return
            val hasExpiredPhoto =
                current.sessions.any { session ->
                    session.photos.any { photo ->
                        photo.image?.expiresAt?.let { !it.isAfter(now) } == true
                    }
                }
            if (!hasExpiredPhoto) return

            request =
                launchRequest(
                    request = { repository.fetchSessions(id) },
                    onStart = { it },
                    onSuccess = { _, sessions -> AttendanceUiState.Content(current.copy(sessions = sessions)) },
                    onFailure = { state, failure ->
                        if (failure == TeamVerificationFailure.NOT_ELIGIBLE) AttendanceUiState.Inactive else state
                    },
                )
        }

        fun refresh() {
            if (request?.isActive == true) return
            request =
                launchRequest(
                    request = ::fetch,
                    onStart = { AttendanceUiState.Loading },
                    onSuccess = { _, value ->
                        if (value.progress == null && value.sessions.isEmpty()) {
                            AttendanceUiState.Empty
                        } else {
                            AttendanceUiState.Content(value)
                        }
                    },
                    onFailure = { _, failure ->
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
