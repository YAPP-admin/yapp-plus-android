package com.yapp.plus.feature.home

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository
import com.yapp.plus.domain.notice.model.NoticeType
import com.yapp.plus.domain.notice.repository.NoticeRepository
import com.yapp.plus.domain.profile.model.MembershipStatus
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.home.model.CurrentWeekSessionUiMapper
import com.yapp.plus.feature.home.model.HomeAttendanceResult
import com.yapp.plus.feature.home.model.HomeNoticeUiModel
import com.yapp.plus.feature.home.model.HomeNoticeUiState
import com.yapp.plus.feature.home.model.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

private const val WEEK_END_OFFSET_DAYS = 6L
private const val MAX_WEEKLY_NOTICES = 3

@HiltViewModel
internal class HomeViewModel
    @Inject
    constructor(
        private val sessionScheduleRepository: SessionScheduleRepository,
        private val noticeRepository: NoticeRepository,
        private val attendanceReadRepository: AttendanceReadRepository,
        private val profileRepository: UserProfileReadRepository,
    ) : BaseViewModel<HomeUiState, Nothing>(HomeUiState()) {
        private var scheduleJob: Job? = null
        private var noticesJob: Job? = null
        private var refreshJob: Job? = null
        private var attendanceResultJob: Job? = null
        private var profileJob: Job? = null
        private var hasRequestedInitialHomeData = false
        private var hasEnteredHome = false

        init {
            loadInitialHomeData()
        }

        private fun loadInitialHomeData() {
            if (hasRequestedInitialHomeData) return
            hasRequestedInitialHomeData = true
            retryCurrentWeekSchedule()
            retryWeeklyNotices()
            refreshStaffStatus()
        }

        private fun refreshStaffStatus() {
            profileJob?.cancel()
            profileJob =
                viewModelScope.launch {
                    val staff = fetchActiveStaff()
                    updateState { it.copy(isActiveStaff = staff ?: it.isActiveStaff, isStaffStatusLoading = false) }
                }
        }

        private suspend fun fetchActiveStaff(): Boolean? =
            try {
                val membership = profileRepository.fetchProfile().membership
                if (membership?.status != MembershipStatus.STAFF) {
                    false
                } else {
                    when (val schedule = sessionScheduleRepository.fetchCurrentGenerationSchedule()) {
                        is YappResult.Success -> membership.generationId == schedule.value.generationId
                        is YappResult.Failure ->
                            if (schedule.reason ==
                                ScheduleFailure.NoActiveGeneration
                            ) {
                                false
                            } else {
                                null
                            }
                    }
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Exception) {
                null
            }

        fun markAttendanceVerified(sessionId: Long) {
            updateState { state ->
                val session =
                    (state.currentWeekSchedule as? AttendanceUiState.Content)?.value
                        ?: return@updateState state
                if (session.sessionId != sessionId) return@updateState state
                if (session.attendanceStatus != AttendanceStatusUiModel.Available) {
                    return@updateState state
                }
                state.copy(
                    currentWeekSchedule =
                        AttendanceUiState.Content(
                            session.copy(
                                attendanceStatus = AttendanceStatusUiModel.CheckedIn,
                                attendanceDisplayStatus = null,
                            ),
                        ),
                )
            }
            refreshAttendancePresentation()
        }

        fun retryCurrentWeekSchedule() {
            if (scheduleJob?.isActive == true || refreshJob?.isActive == true) return
            attendanceResultJob?.cancel()
            scheduleJob =
                viewModelScope.launch {
                    updateState {
                        it.copy(
                            currentWeekSchedule = AttendanceUiState.Loading,
                            isTeamScheduleFresh = false,
                        )
                    }
                    val schedule = fetchCurrentWeekScheduleState()
                    ensureActive()
                    updateState { it.withCheckedSchedule(schedule) }
                    refreshAttendancePresentation()
                }
        }

        fun onHomeEntered() {
            if (!hasEnteredHome) {
                hasEnteredHome = true
                return
            }
            val session = (uiState.value.currentWeekSchedule as? AttendanceUiState.Content)?.value ?: return
            if (session.type != SessionType.TEAM ||
                scheduleJob?.isActive == true ||
                refreshJob?.isActive == true
            ) {
                return
            }
            updateState { it.copy(isTeamScheduleFresh = false) }
            scheduleJob =
                viewModelScope.launch {
                    val schedule = fetchCurrentWeekScheduleState()
                    ensureActive()
                    if (schedule != AttendanceUiState.Error) {
                        updateState { it.withCheckedSchedule(schedule) }
                        refreshAttendancePresentation()
                    }
                }
        }

        private fun HomeUiState.withCheckedSchedule(
            schedule: AttendanceUiState<CurrentWeekSessionUiModel>,
        ): HomeUiState =
            copy(
                currentWeekSchedule = schedule,
                teamScheduleRevision = teamScheduleRevision + 1,
                isTeamScheduleFresh = schedule is AttendanceUiState.Content,
            )

        fun refreshHome() {
            if (uiState.value.isRefreshing || refreshJob?.isActive == true) return
            refreshStaffStatus()
            scheduleJob?.cancel()
            noticesJob?.cancel()
            attendanceResultJob?.cancel()
            refreshJob =
                viewModelScope.launch {
                    updateState { it.copy(isRefreshing = true, isTeamScheduleFresh = false) }
                    try {
                        val (schedule, notices) =
                            coroutineScope {
                                val scheduleRequest = async { fetchCurrentWeekScheduleState() }
                                val noticesRequest = async { fetchWeeklyNotices() }
                                scheduleRequest.await() to noticesRequest.await()
                            }
                        updateState {
                            it.withCheckedSchedule(schedule).copy(weeklyNotices = notices)
                        }
                        refreshAttendancePresentation()
                    } finally {
                        updateState { it.copy(isRefreshing = false) }
                    }
                }
        }

        private fun refreshAttendancePresentation() {
            attendanceResultJob?.cancel()
            val session = (uiState.value.currentWeekSchedule as? AttendanceUiState.Content)?.value
            val displayStatus = session?.attendanceDisplayStatus
            if (session != null && displayStatus != null) {
                updateState { it.copy(attendanceResult = HomeAttendanceResult(session.sessionId, displayStatus)) }
                return
            }
            val target = session?.takeIf { it.canLoadAttendanceResult() }
            updateState {
                it.copy(
                    attendanceResult =
                        it.attendanceResult?.takeIf { result ->
                            target != null &&
                                result.sessionId == target.sessionId &&
                                result.status.isHomeMarkFor(target.attendanceStatus)
                        },
                )
            }
            if (target == null) return
            attendanceResultJob =
                viewModelScope.launch {
                    val result = fetchAttendanceResult(target.sessionId)
                    ensureActive()
                    updateState { state ->
                        val current = (state.currentWeekSchedule as? AttendanceUiState.Content)?.value
                        if (current == null ||
                            current.sessionId != target.sessionId ||
                            current.attendanceStatus != target.attendanceStatus ||
                            current.attendanceDisplayStatus != null
                        ) {
                            state
                        } else {
                            val presentation = result?.takeIf { it.isHomeMarkFor(current.attendanceStatus) }
                            state.copy(
                                attendanceResult = presentation?.let { HomeAttendanceResult(target.sessionId, it) },
                            )
                        }
                    }
                }
        }

        private suspend fun fetchAttendanceResult(sessionId: Long): AttendanceResultStatus? {
            var cursor: String? = null
            val visitedCursors = mutableSetOf<String>()
            return try {
                do {
                    val page = attendanceReadRepository.fetchHistory(cursor)
                    val result = page.items.find { it.sessionId == sessionId }?.status
                    if (result != null) return result
                    cursor = page.nextCursor
                } while (cursor != null && visitedCursors.add(cursor))
                null
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Exception) {
                null
            }
        }

        private fun CurrentWeekSessionUiModel.canLoadAttendanceResult(): Boolean {
            if (type == SessionType.TEAM) return false
            if (attendanceStatus !in
                setOf(
                    AttendanceStatusUiModel.CheckedIn,
                    AttendanceStatusUiModel.NotOpen,
                    AttendanceStatusUiModel.Absent,
                )
            ) {
                return false
            }
            val start = sessionDate?.let { date -> startTime?.let(date::atTime) } ?: return false
            return start <= LocalDateTime.now(SEOUL_ZONE)
        }

        private fun AttendanceResultStatus.isHomeMarkFor(status: AttendanceStatusUiModel): Boolean =
            when (this) {
                AttendanceResultStatus.LATE, AttendanceResultStatus.LATE_AND_EARLY_LEAVE ->
                    status == AttendanceStatusUiModel.CheckedIn
                AttendanceResultStatus.ABSENT -> true
                else -> false
            }

        fun retryWeeklyNotices() {
            if (noticesJob?.isActive == true || refreshJob?.isActive == true) return
            noticesJob =
                viewModelScope.launch {
                    updateState { it.copy(weeklyNotices = HomeNoticeUiState.Loading) }
                    val notices = fetchWeeklyNotices()
                    updateState { it.copy(weeklyNotices = notices) }
                }
        }

        private suspend fun fetchCurrentWeekScheduleState(): AttendanceUiState<CurrentWeekSessionUiModel> =
            try {
                when (val result = sessionScheduleRepository.fetchCurrentWeekSchedule()) {
                    is YappResult.Success -> CurrentWeekSessionUiMapper.toUiState(result.value)
                    is YappResult.Failure -> scheduleState(result.reason)
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Exception) {
                AttendanceUiState.Error
            }

        private fun scheduleState(reason: ScheduleFailure): AttendanceUiState<CurrentWeekSessionUiModel> =
            when (reason) {
                ScheduleFailure.NoActiveGeneration -> AttendanceUiState.Inactive
                ScheduleFailure.Unavailable -> AttendanceUiState.Error
            }

        private suspend fun fetchWeeklyNotices(): HomeNoticeUiState =
            try {
                val weekStart =
                    LocalDate
                        .now(SEOUL_ZONE)
                        .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                val items =
                    noticeRepository
                        .fetchNotices()
                        .items
                        .filter { it.createdDate in weekStart..weekStart.plusDays(WEEK_END_OFFSET_DAYS) }
                        .take(MAX_WEEKLY_NOTICES)
                        .map {
                            HomeNoticeUiModel(
                                id = it.id,
                                title = it.title,
                                isSessionNotice = it.type == NoticeType.SESSION,
                                isAssignmentNotice = it.type == NoticeType.ASSIGNMENT,
                            )
                        }
                if (items.isEmpty()) HomeNoticeUiState.Empty else HomeNoticeUiState.Content(items)
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Exception) {
                HomeNoticeUiState.Error
            }
    }
