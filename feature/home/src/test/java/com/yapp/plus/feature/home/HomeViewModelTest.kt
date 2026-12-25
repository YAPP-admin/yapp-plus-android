package com.yapp.plus.feature.home

import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.attendance.model.AttendanceHistoryEntry
import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.notice.model.NoticePage
import com.yapp.plus.domain.notice.model.NoticeSummary
import com.yapp.plus.domain.notice.model.NoticeType
import com.yapp.plus.domain.profile.model.MembershipStatus
import com.yapp.plus.domain.profile.model.UserMembership
import com.yapp.plus.domain.profile.model.UserProfile
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import com.yapp.plus.domain.session.model.AttendanceStatus
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.home.model.HomeAttendanceResult
import com.yapp.plus.feature.home.model.HomeNoticeUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val profileRepository = UserProfileReadRepository { UserProfile(1, "회원", null) }

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun homeReentryRefreshesOnlyTeamScheduleAndKeepsContent() =
        runTest(mainDispatcherRule.dispatcher) {
            val repository =
                FakeSessionScheduleRepository().apply {
                    sessionType = SessionType.TEAM
                    attendanceStatus = AttendanceStatus.PENDING_APPROVAL
                }
            val notices = FakeHomeNoticeRepository()
            val model = HomeViewModel(repository, notices, FakeAttendanceReadRepository(), profileRepository)
            advanceUntilIdle()
            model.onHomeEntered()
            assertEquals(1, repository.currentWeekRequestCount)
            val current = model.uiState.value.currentWeekSchedule
            val revision = model.uiState.value.teamScheduleRevision
            val gate = CompletableDeferred<Unit>()
            repository.gate = gate
            repository.attendanceStatus = AttendanceStatus.CHECKED_IN
            model.onHomeEntered()
            runCurrent()
            assertEquals(current, model.uiState.value.currentWeekSchedule)
            assertFalse(model.uiState.value.isTeamScheduleFresh)
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(2, repository.currentWeekRequestCount)
            assertEquals(1, notices.requestCount)
            assertEquals(revision + 1, model.uiState.value.teamScheduleRevision)
            assertTrue(model.uiState.value.isTeamScheduleFresh)
            val session = (model.uiState.value.currentWeekSchedule as AttendanceUiState.Content).value
            assertEquals(AttendanceStatusUiModel.CheckedIn, session.attendanceStatus)
        }

    @Test
    fun inactiveGenerationShowsNormalState() =
        runTest {
            val repository =
                FakeSessionScheduleRepository().apply {
                    currentWeekFailure = ScheduleFailure.NoActiveGeneration
                }
            val viewModel =
                HomeViewModel(repository, FakeHomeNoticeRepository(), FakeAttendanceReadRepository(), profileRepository)
            advanceUntilIdle()
            assertEquals(AttendanceUiState.Inactive, viewModel.uiState.value.currentWeekSchedule)
        }

    @Test
    fun requestFailureShowsErrorAndRetryLoadsCurrentWeek() =
        runTest(mainDispatcherRule.dispatcher) {
            val scheduleRepository =
                FakeSessionScheduleRepository().apply {
                    currentWeekFailure = ScheduleFailure.Unavailable
                }
            val noticeRepository = FakeHomeNoticeRepository()
            val viewModel =
                HomeViewModel(scheduleRepository, noticeRepository, FakeAttendanceReadRepository(), profileRepository)

            advanceUntilIdle()
            assertEquals(AttendanceUiState.Error, viewModel.uiState.value.currentWeekSchedule)
            assertFalse(viewModel.uiState.value.isLoading)

            scheduleRepository.currentWeekFailure = null
            viewModel.retryCurrentWeekSchedule()
            advanceUntilIdle()

            assertEquals(2, scheduleRepository.currentWeekRequestCount)
            assertEquals(1, noticeRepository.requestCount)
            assertEquals(
                AttendanceUiState.Content(
                    CurrentWeekSessionUiModel(
                        name = "개발 세션",
                        startTimeLabel = "오후 2시",
                        location = "DMC 첨단산업센터",
                        attendanceStatus = AttendanceStatusUiModel.NotOpen,
                        sessionId = 1,
                        weekStartDate = LocalDate.of(2026, 10, 18),
                        sessionDate = LocalDate.of(2026, 10, 24),
                        startTime = LocalTime.of(14, 0),
                    ),
                ),
                viewModel.uiState.value.currentWeekSchedule,
            )
        }

    @Test
    fun homeRequestsRunInParallelAndInitialLoadDoesNotRepeat() =
        runTest(mainDispatcherRule.dispatcher) {
            val scheduleGate = CompletableDeferred<Unit>()
            val noticeGate = CompletableDeferred<Unit>()
            val scheduleRepository = FakeSessionScheduleRepository().apply { gate = scheduleGate }
            val noticeRepository = FakeHomeNoticeRepository().apply { gate = noticeGate }
            val viewModel =
                HomeViewModel(scheduleRepository, noticeRepository, FakeAttendanceReadRepository(), profileRepository)

            runCurrent()
            assertEquals(1, scheduleRepository.currentWeekRequestCount)
            assertEquals(1, noticeRepository.requestCount)
            assertTrue(viewModel.uiState.value.isLoading)

            scheduleGate.complete(Unit)
            runCurrent()
            assertTrue(viewModel.uiState.value.isLoading)

            noticeGate.complete(Unit)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isLoading)

            assertEquals(1, scheduleRepository.currentWeekRequestCount)
            assertEquals(1, noticeRepository.requestCount)
        }

    @Test
    fun pullToRefreshKeepsCurrentContentUntilBothRequestsFinish() =
        runTest(mainDispatcherRule.dispatcher) {
            val scheduleRepository = FakeSessionScheduleRepository()
            val noticeRepository = FakeHomeNoticeRepository()
            val viewModel =
                HomeViewModel(scheduleRepository, noticeRepository, FakeAttendanceReadRepository(), profileRepository)
            advanceUntilIdle()

            val currentSchedule = viewModel.uiState.value.currentWeekSchedule
            val scheduleGate = CompletableDeferred<Unit>()
            val noticeGate = CompletableDeferred<Unit>()
            scheduleRepository.gate = scheduleGate
            noticeRepository.gate = noticeGate

            viewModel.refreshHome()
            runCurrent()

            assertTrue(viewModel.uiState.value.isRefreshing)
            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(currentSchedule, viewModel.uiState.value.currentWeekSchedule)
            assertEquals(HomeNoticeUiState.Empty, viewModel.uiState.value.weeklyNotices)
            assertEquals(2, scheduleRepository.currentWeekRequestCount)
            assertEquals(2, noticeRepository.requestCount)

            viewModel.refreshHome()
            assertEquals(2, scheduleRepository.currentWeekRequestCount)
            assertEquals(2, noticeRepository.requestCount)

            noticeGate.complete(Unit)
            runCurrent()
            assertTrue(viewModel.uiState.value.isRefreshing)

            scheduleGate.complete(Unit)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isRefreshing)
        }

    @Test
    fun scheduleFailurePreservesNoticesThatFinishedFirst() =
        runTest(mainDispatcherRule.dispatcher) {
            val scheduleGate = CompletableDeferred<Unit>()
            val scheduleRepository =
                FakeSessionScheduleRepository().apply {
                    gate = scheduleGate
                    currentWeekFailure = ScheduleFailure.Unavailable
                }
            val viewModel =
                HomeViewModel(
                    scheduleRepository,
                    FakeHomeNoticeRepository(),
                    FakeAttendanceReadRepository(),
                    profileRepository,
                )

            runCurrent()
            assertEquals(HomeNoticeUiState.Empty, viewModel.uiState.value.weeklyNotices)
            assertTrue(viewModel.uiState.value.isLoading)

            scheduleGate.complete(Unit)
            advanceUntilIdle()
            assertEquals(AttendanceUiState.Error, viewModel.uiState.value.currentWeekSchedule)
            assertEquals(HomeNoticeUiState.Empty, viewModel.uiState.value.weeklyNotices)
            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun freshServerStatusReplacesVerificationResultForCurrentSession() =
        runTest(mainDispatcherRule.dispatcher) {
            val repository =
                FakeSessionScheduleRepository().apply {
                    attendanceStatus = AttendanceStatus.AVAILABLE
                }
            val viewModel =
                HomeViewModel(repository, FakeHomeNoticeRepository(), FakeAttendanceReadRepository(), profileRepository)
            advanceUntilIdle()

            viewModel.markAttendanceVerified(sessionId = 2)
            assertEquals(AttendanceStatusUiModel.Available, viewModel.currentAttendanceStatus())

            viewModel.markAttendanceVerified(sessionId = 1)
            assertEquals(AttendanceStatusUiModel.CheckedIn, viewModel.currentAttendanceStatus())

            viewModel.retryCurrentWeekSchedule()
            advanceUntilIdle()
            assertEquals(AttendanceStatusUiModel.Available, viewModel.currentAttendanceStatus())
            assertEquals(2, repository.currentWeekRequestCount)
        }

    @Test
    fun lateAttendanceUsesMatchingServerHistoryAcrossPages() =
        runTest(mainDispatcherRule.dispatcher) {
            val schedule =
                FakeSessionScheduleRepository().apply {
                    attendanceStatus = AttendanceStatus.CHECKED_IN
                    sessionDate = LocalDate.of(2000, 1, 1)
                }
            val history =
                FakeAttendanceReadRepository().apply {
                    pages =
                        mapOf(
                            null to AttendanceHistoryPage(2, 2, emptyList(), "next"),
                            "next" to
                                AttendanceHistoryPage(
                                    2,
                                    2,
                                    listOf(
                                        AttendanceHistoryEntry(1, "개발 세션", AttendanceResultStatus.LATE, null),
                                    ),
                                    null,
                                ),
                        )
                }
            val viewModel = HomeViewModel(schedule, FakeHomeNoticeRepository(), history, profileRepository)
            advanceUntilIdle()

            assertEquals(HomeAttendanceResult(1, AttendanceResultStatus.LATE), viewModel.uiState.value.attendanceResult)
            assertEquals(listOf(null, "next"), history.requestedCursors)
        }

    @Test
    fun currentWeekResultOverridesHistoryAndKeepsAttendanceFlow() =
        runTest(mainDispatcherRule.dispatcher) {
            val schedule =
                FakeSessionScheduleRepository().apply {
                    attendanceStatus = AttendanceStatus.NOT_OPEN
                    attendanceDisplayStatus = AttendanceResultStatus.EARLY_LEAVE
                    sessionDate = LocalDate.of(2000, 1, 1)
                }
            val history = historyWithStatus(AttendanceResultStatus.ABSENT)
            val viewModel = HomeViewModel(schedule, FakeHomeNoticeRepository(), history, profileRepository)
            advanceUntilIdle()

            for (status in AttendanceResultStatus.entries) {
                schedule.attendanceDisplayStatus = status
                viewModel.refreshHome()
                advanceUntilIdle()

                assertEquals(HomeAttendanceResult(1, status), viewModel.uiState.value.attendanceResult)
                assertEquals(AttendanceStatusUiModel.NotOpen, viewModel.currentAttendanceStatus())
            }
            assertTrue(history.requestedCursors.isEmpty())
        }

    @Test
    fun teamDisplayResultIsAuthoritativeAndLegacyFallbackDoesNotQueryHistory() =
        runTest(mainDispatcherRule.dispatcher) {
            val schedule =
                FakeSessionScheduleRepository().apply {
                    sessionType = SessionType.TEAM
                    attendanceStatus = AttendanceStatus.PENDING_APPROVAL
                    attendanceDisplayStatus = AttendanceResultStatus.UNDECIDED
                }
            val history = historyWithStatus(AttendanceResultStatus.ABSENT)
            val viewModel = HomeViewModel(schedule, FakeHomeNoticeRepository(), history, profileRepository)
            advanceUntilIdle()

            assertEquals(
                HomeAttendanceResult(1, AttendanceResultStatus.UNDECIDED),
                viewModel.uiState.value.attendanceResult,
            )

            schedule.attendanceStatus = AttendanceStatus.CHECKED_IN
            schedule.attendanceDisplayStatus = AttendanceResultStatus.PRESENT
            viewModel.refreshHome()
            advanceUntilIdle()
            assertEquals(
                HomeAttendanceResult(1, AttendanceResultStatus.PRESENT),
                viewModel.uiState.value.attendanceResult,
            )

            schedule.attendanceDisplayStatus = null
            viewModel.refreshHome()
            advanceUntilIdle()
            assertEquals(null, viewModel.uiState.value.attendanceResult)
            assertTrue(history.requestedCursors.isEmpty())
        }

    @Test
    fun unavailableHistoryKeepsGenericCheckedInPresentation() =
        runTest(mainDispatcherRule.dispatcher) {
            val schedule =
                FakeSessionScheduleRepository().apply {
                    attendanceStatus = AttendanceStatus.CHECKED_IN
                    sessionDate = LocalDate.of(2000, 1, 1)
                }
            val history =
                FakeAttendanceReadRepository().apply {
                    failure = IllegalStateException("unavailable")
                }
            val viewModel = HomeViewModel(schedule, FakeHomeNoticeRepository(), history, profileRepository)
            advanceUntilIdle()

            assertEquals(null, viewModel.uiState.value.attendanceResult)
            assertEquals(AttendanceStatusUiModel.CheckedIn, viewModel.currentAttendanceStatus())
        }

    @Test
    fun confirmedAbsenceUsesHistoryWhenHomeIsNotOpen() =
        runTest(mainDispatcherRule.dispatcher) {
            val schedule =
                FakeSessionScheduleRepository().apply {
                    attendanceStatus = AttendanceStatus.NOT_OPEN
                    sessionDate = LocalDate.of(2000, 1, 1)
                }
            val history = historyWithStatus(AttendanceResultStatus.ABSENT)
            val viewModel = HomeViewModel(schedule, FakeHomeNoticeRepository(), history, profileRepository)
            advanceUntilIdle()

            assertEquals(
                HomeAttendanceResult(1, AttendanceResultStatus.ABSENT),
                viewModel.uiState.value.attendanceResult,
            )
            assertEquals(AttendanceStatusUiModel.NotOpen, viewModel.currentAttendanceStatus())
        }

    @Test
    fun excusedAbsenceDoesNotUseAbsentPresentation() =
        runTest(mainDispatcherRule.dispatcher) {
            val schedule =
                FakeSessionScheduleRepository().apply {
                    sessionDate = LocalDate.of(2000, 1, 1)
                }
            val history = historyWithStatus(AttendanceResultStatus.EXCUSED_ABSENCE)
            val viewModel = HomeViewModel(schedule, FakeHomeNoticeRepository(), history, profileRepository)
            advanceUntilIdle()

            assertEquals(null, viewModel.uiState.value.attendanceResult)
        }

    @Test
    fun weeklyNoticesFilterToCurrentWeekAndRetryAfterFailure() =
        runTest(mainDispatcherRule.dispatcher) {
            val today = LocalDate.now(SEOUL_ZONE)
            val noticeRepository =
                FakeHomeNoticeRepository().apply {
                    noticeError = IllegalStateException("temporary failure")
                }
            val viewModel =
                HomeViewModel(
                    FakeSessionScheduleRepository(),
                    noticeRepository,
                    FakeAttendanceReadRepository(),
                    profileRepository,
                )

            advanceUntilIdle()
            assertEquals(HomeNoticeUiState.Error, viewModel.uiState.value.weeklyNotices)

            noticeRepository.noticeError = null
            noticeRepository.page =
                NoticePage(
                    totalCount = 6,
                    items =
                        (1L..5L).map {
                            NoticeSummary(it, "공지", NoticeType.ASSIGNMENT, today, 2)
                        } +
                            NoticeSummary(
                                6,
                                "지난 주",
                                NoticeType.SESSION,
                                today.minusWeeks(1),
                                null,
                            ),
                    nextCursor = null,
                )
            viewModel.retryWeeklyNotices()
            advanceUntilIdle()

            val notices = viewModel.uiState.value.weeklyNotices as HomeNoticeUiState.Content
            assertEquals(listOf(1L, 2L, 3L), notices.notices.map { it.id })
            assertTrue(notices.notices.all { it.isAssignmentNotice })
            assertEquals(2, noticeRepository.requestCount)
        }

    @Test
    fun activeStaffIsIdentifiedByCurrentGeneration() =
        runTest(mainDispatcherRule.dispatcher) {
            val repository = FakeSessionScheduleRepository()
            val staff =
                UserProfileReadRepository {
                    UserProfile(1, "운영진", UserMembership(MembershipStatus.STAFF, 19, 19, null))
                }
            val model = HomeViewModel(repository, FakeHomeNoticeRepository(), FakeAttendanceReadRepository(), staff)
            advanceUntilIdle()
            assertTrue(model.uiState.value.isActiveStaff)
        }

    @Test
    fun formerStaffIsNotTreatedAsActiveStaff() =
        runTest(mainDispatcherRule.dispatcher) {
            val repository = FakeSessionScheduleRepository()
            val staff =
                UserProfileReadRepository {
                    UserProfile(1, "이전 운영진", UserMembership(MembershipStatus.STAFF, 18, 18, null))
                }
            val model = HomeViewModel(repository, FakeHomeNoticeRepository(), FakeAttendanceReadRepository(), staff)
            advanceUntilIdle()
            assertFalse(model.uiState.value.isActiveStaff)
        }

    private fun historyWithStatus(status: AttendanceResultStatus): FakeAttendanceReadRepository {
        val entry = AttendanceHistoryEntry(1, "개발 세션", status, null)
        val page = AttendanceHistoryPage(1, 1, listOf(entry), null)
        return FakeAttendanceReadRepository().apply { pages = mapOf(null to page) }
    }

    private fun HomeViewModel.currentAttendanceStatus(): AttendanceStatusUiModel =
        (uiState.value.currentWeekSchedule as AttendanceUiState.Content).value.attendanceStatus
}
