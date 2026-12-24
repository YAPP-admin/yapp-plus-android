package com.yapp.plus.feature.home.team.verification

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoStatus
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository
import com.yapp.plus.domain.attendance.repository.TeamAttendanceReadRepository
import com.yapp.plus.domain.attendance.repository.TeamAttendanceRepository
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.home.team.verification.model.HomeTeamAttendanceUiState
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoInput
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoReceiptUiModel
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoViewerUiState
import com.yapp.plus.feature.home.team.verification.model.teamTimeFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import com.yapp.plus.core.designsystem.R as DesignSystemR

@HiltViewModel
internal class HomeTeamAttendanceViewModel
    @Inject
    constructor(
        private val read: TeamAttendanceReadRepository,
        private val write: TeamAttendanceRepository,
        private val history: AttendanceReadRepository,
    ) : BaseViewModel<HomeTeamAttendanceUiState, Nothing>(HomeTeamAttendanceUiState()) {
        private var lookup: Job? = null
        private var photoLookup: Job? = null
        private var operation: Job? = null
        private var session: CurrentWeekSessionUiModel? = null

        fun updateSession(
            target: CurrentWeekSessionUiModel?,
            revision: Long = uiState.value.scheduleRevision,
        ) {
            val previous = session
            val sessionChanged = target?.sessionId != previous?.sessionId
            val attendanceChanged = target?.attendanceStatus != previous?.attendanceStatus
            val revisionChanged = revision != uiState.value.scheduleRevision
            if (!sessionChanged && !attendanceChanged && !revisionChanged) return
            if (!sessionChanged && uiState.value.isActive) return
            session = target

            lookup?.cancel()
            if (sessionChanged) {
                cancelFlow()
                updateState { HomeTeamAttendanceUiState(sessionId = target?.sessionId, scheduleRevision = revision) }
            }
            if (!sessionChanged) {
                updateState { it.copy(scheduleRevision = revision, latest = AttendanceUiState.Loading) }
            }
            refresh()
        }

        fun refresh() {
            val target = session ?: return
            if (lookup?.isActive == true || uiState.value.isActive) return
            updateState { it.copy(latest = AttendanceUiState.Loading, isAbsent = false) }
            if (target.attendanceStatus == AttendanceStatusUiModel.NotEligible) return
            lookup = viewModelScope.launch { fetchLatest(target) }
        }

        fun openSubmittedPhoto() {
            if (uiState.value.isActive || uiState.value.photo?.image == null) return
            loadSubmittedPhoto()
        }

        fun closeSubmittedPhoto() {
            photoLookup?.cancel()
            updateState { it.copy(photoViewer = null) }
        }

        fun openGuide(now: Instant = Instant.now()) {
            val current = uiState.value
            if (session?.canUploadTeamPhoto(now) != true || current.isActive) return
            if (current.latest !is AttendanceUiState.Content) return
            if (current.photo?.status == TeamAttendancePhotoStatus.APPROVED) return
            updateState { it.copy(guide = true, error = null) }
        }

        fun preparePhoto(): Boolean {
            if (!uiState.value.guide) return false
            updateState { it.copy(guide = false, preparing = true) }
            return true
        }

        fun photoPicked(
            input: HomeTeamPhotoInput?,
            invalid: Boolean = false,
        ) {
            if (!uiState.value.preparing) return
            updateState {
                it.copy(
                    preparing = false,
                    input = input,
                    guide = invalid,
                    error = DesignSystemR.string.home_team_photo_invalid.takeIf { invalid },
                )
            }
            if (input != null) loadRoster()
        }

        private fun loadRoster() {
            val id = session?.sessionId ?: return
            if (uiState.value.input == null || operation?.isActive == true) return
            updateState { it.copy(preparing = true, error = null) }
            operation =
                viewModelScope.launch {
                    try {
                        val roster = read.fetchTeamRoster(id)
                        ensureActive()
                        updateState {
                            it.copy(roster = roster, selected = setOf(roster.selfMembershipId))
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        return@launch
                    } finally {
                        if (isActive) updateState { it.copy(preparing = false) }
                    }
                }
        }

        fun selectMember(
            id: Long,
            selected: Boolean,
        ) {
            updateState { current ->
                val roster = current.roster ?: return@updateState current
                if (current.isSubmitting || id == roster.selfMembershipId) return@updateState current
                if (roster.members.none { it.membershipId == id }) return@updateState current
                current.copy(selected = if (selected) current.selected + id else current.selected - id)
            }
        }

        fun submit(clock: Clock = Clock.systemUTC()) {
            val target = session ?: return
            val draft = uiState.value
            val input = draft.input ?: return
            if (draft.roster == null || operation?.isActive == true || draft.uncertain) return
            if (!target.canUploadTeamPhoto(clock.instant())) {
                submissionFailed(uncertain = false, error = DesignSystemR.string.attendance_status_not_open)
                return
            }
            updateState { it.copy(isSubmitting = true, uploadFailed = false, error = null) }
            operation = viewModelScope.launch { submitPhoto(target, draft, input, clock) }
        }

        fun closeFlow() {
            if (uiState.value.isSubmitting) return
            discardFlow()
        }

        fun discardFlow() {
            cancelFlow()
            updateState {
                HomeTeamAttendanceUiState(
                    sessionId = it.sessionId,
                    scheduleRevision = it.scheduleRevision,
                    latest = it.latest,
                    isAbsent = it.isAbsent,
                )
            }
        }

        private fun cancelFlow() {
            operation?.cancel()
            photoLookup?.cancel()
        }

        private fun loadSubmittedPhoto() {
            val current = uiState.value
            val sessionId = current.sessionId ?: return
            val photoId = current.photo?.photoId ?: return
            if (photoLookup?.isActive == true) return

            updateState { it.copy(photoViewer = HomeTeamPhotoViewerUiState.Loading) }
            photoLookup =
                viewModelScope.launch {
                    try {
                        val photo = read.fetchLatestPhoto(sessionId)
                        val image = photo?.image
                        val viewer =
                            when {
                                photo?.photoId != photoId || image == null -> HomeTeamPhotoViewerUiState.Unavailable
                                !image.expiresAt.isAfter(Instant.now()) -> HomeTeamPhotoViewerUiState.Error
                                else -> HomeTeamPhotoViewerUiState.Content(image)
                            }
                        ensureActive()
                        updateState {
                            it.copy(latest = AttendanceUiState.Content(photo), photoViewer = viewer)
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        ensureActive()
                        updateState { it.copy(photoViewer = HomeTeamPhotoViewerUiState.Error) }
                    }
                }
        }

        private suspend fun fetchLatest(target: CurrentWeekSessionUiModel) {
            try {
                val photo = read.fetchLatestPhoto(target.sessionId)
                val needsHistory =
                    target.attendanceStatus != AttendanceStatusUiModel.CheckedIn &&
                        (
                            photo?.status == TeamAttendancePhotoStatus.APPROVED ||
                                (photo == null && target.attendanceStatus == AttendanceStatusUiModel.NotOpen)
                        )
                val isAbsent =
                    target.attendanceStatus == AttendanceStatusUiModel.Absent ||
                        needsHistory &&
                        history.fetchHistory().items.any {
                            it.sessionId == target.sessionId && it.isAbsent
                        }
                currentCoroutineContext().ensureActive()
                updateState { it.copy(latest = AttendanceUiState.Content(photo), isAbsent = isAbsent) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                currentCoroutineContext().ensureActive()
                updateState { it.copy(latest = AttendanceUiState.Error) }
            }
        }

        private suspend fun submitPhoto(
            target: CurrentWeekSessionUiModel,
            draft: HomeTeamAttendanceUiState,
            input: HomeTeamPhotoInput,
            clock: Clock,
        ) {
            var requestedSubmission = false
            val result =
                try {
                    val key =
                        write.uploadPhoto(
                            sessionId = target.sessionId,
                            filename = input.filename,
                            contentType = input.contentType,
                            bytes = input.bytes,
                        )
                    currentCoroutineContext().ensureActive()
                    if (session?.canUploadTeamPhoto(clock.instant()) != true) {
                        submissionFailed(uncertain = false, error = DesignSystemR.string.attendance_status_not_open)
                        return
                    }
                    requestedSubmission = true
                    write.submitPhoto(target.sessionId, key, draft.selected)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    currentCoroutineContext().ensureActive()
                    if (requestedSubmission) {
                        submissionFailed(uncertain = true, error = DesignSystemR.string.home_team_photo_uncertain)
                    } else {
                        updateState { it.copy(isSubmitting = false, uploadFailed = true) }
                    }
                    return
                }
            currentCoroutineContext().ensureActive()
            val roster = checkNotNull(draft.roster)
            val selected = roster.members.filter { it.membershipId in draft.selected }
            val receipt =
                HomeTeamPhotoReceiptUiModel(
                    teamName = roster.teamName,
                    submittedTimeLabel = teamTimeFormat.format(result.submittedAt.atZone(SEOUL_ZONE)),
                    attendeeCount = selected.size,
                    teamMemberCount = roster.members.size,
                    attendeeNamesLabel = selected.joinToString(", ") { it.name },
                )
            updateState {
                it.copy(input = null, roster = null, receipt = receipt, isSubmitting = false)
            }
            loadReceiptUploadTime(target.sessionId, result.photoId, receipt)
        }

        private suspend fun loadReceiptUploadTime(
            sessionId: Long,
            photoId: Long,
            receipt: HomeTeamPhotoReceiptUiModel,
        ) {
            val photo =
                try {
                    read.fetchLatestPhoto(sessionId)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    return
                }
            currentCoroutineContext().ensureActive()
            if (photo?.photoId != photoId) return
            val uploadTime = photo.uploadedTime.format(teamTimeFormat)
            updateState { current ->
                if (current.receipt != receipt) return@updateState current
                current.copy(receipt = receipt.copy(uploadTimeLabel = uploadTime))
            }
        }

        private fun submissionFailed(
            uncertain: Boolean,
            error: Int,
        ) {
            updateState {
                it.copy(isSubmitting = false, uploadFailed = false, uncertain = uncertain, error = error)
            }
        }
    }
