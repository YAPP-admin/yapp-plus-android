package com.yapp.plus.feature.home

import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.notice.model.NoticePage
import com.yapp.plus.domain.notice.model.NoticeSummary
import com.yapp.plus.domain.notice.model.NoticeType
import com.yapp.plus.domain.session.model.AttendanceStatus
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.time.SEOUL_ZONE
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
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun inactiveGenerationShowsNormalState() =
        runTest {
            val repository =
                FakeSessionScheduleRepository().apply {
                    currentWeekFailure = ScheduleFailure.NoActiveGeneration
                }
            val viewModel = HomeViewModel(repository, FakeHomeNoticeRepository())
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
            val viewModel = HomeViewModel(scheduleRepository, noticeRepository)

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
            val viewModel = HomeViewModel(scheduleRepository, noticeRepository)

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
            val viewModel = HomeViewModel(scheduleRepository, noticeRepository)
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
            val viewModel = HomeViewModel(scheduleRepository, FakeHomeNoticeRepository())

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
            val viewModel = HomeViewModel(repository, FakeHomeNoticeRepository())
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
    fun weeklyNoticesFilterToCurrentWeekAndRetryAfterFailure() =
        runTest(mainDispatcherRule.dispatcher) {
            val today = LocalDate.now(SEOUL_ZONE)
            val noticeRepository =
                FakeHomeNoticeRepository().apply {
                    noticeError = IllegalStateException("temporary failure")
                }
            val viewModel = HomeViewModel(FakeSessionScheduleRepository(), noticeRepository)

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

    private fun HomeViewModel.currentAttendanceStatus(): AttendanceStatusUiModel =
        (uiState.value.currentWeekSchedule as AttendanceUiState.Content).value.attendanceStatus
}
