package com.yapp.plus.feature.home

import androidx.lifecycle.ViewModelStore
import com.yapp.plus.domain.attendance.model.AttendanceException
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.attendance.model.CurrentAttendanceReport
import com.yapp.plus.domain.attendance.repository.AttendanceRepository
import com.yapp.plus.feature.home.model.HomeInteractionEvent
import com.yapp.plus.feature.home.model.HomeSheet
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import com.yapp.plus.core.designsystem.R as DesignSystemR

@OptIn(ExperimentalCoroutinesApi::class)
class HomeReportViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun requiresReasonForEveryReportTypeAndPreservesOriginalInput() =
        runTest {
            val requests = mutableListOf<Pair<AttendanceReportType, String>>()
            val viewModel =
                viewModel(
                    repository { type, reason ->
                        requests += type to reason
                        42L
                    },
                )
            val events = mutableListOf<HomeInteractionEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            val date = LocalDate.of(2026, 11, 21)
            val time = LocalTime.of(14, 0)
            val beforeStart = Instant.parse("2026-11-21T04:59:59Z")

            for (type in AttendanceReportType.entries) {
                viewModel.openReport()
                viewModel.selectReportType(type)
                viewModel.confirmReport(date, time, beforeStart)
                assertEquals(HomeSheet.ReportReason, viewModel.uiState.value.sheet)

                val previousRequests = requests.size
                for (reason in listOf("", "가", " \t\u3000")) {
                    viewModel.updateReportReason(reason)
                    viewModel.confirmReport(date, time, beforeStart)
                    advanceUntilIdle()
                    assertEquals(previousRequests, requests.size)
                    assertEquals(previousRequests, events.size)
                    assertFalse(viewModel.uiState.value.isSubmitting)
                    assertEquals(reason, viewModel.uiState.value.reportReason)
                    assertEquals(
                        DesignSystemR.string.home_report_reason_required,
                        viewModel.uiState.value.errorResource,
                    )
                }

                viewModel.updateReportReason("  개인 일정  ")
                viewModel.confirmReport(date, time, beforeStart)
                advanceUntilIdle()
                assertEquals(previousRequests + 1, requests.size)
                assertEquals(type to "  개인 일정  ", requests.last())
                assertEquals(HomeInteractionEvent.ReportCompleted, events.last())
                assertEquals(requests.size, events.size)
            }
        }

    @Test fun reportSelectsTypeThenReasonAndPreventsDuplicateSubmission() =
        runTest {
            val response = CompletableDeferred<Long>()
            val requests = mutableListOf<Pair<AttendanceReportType, String>>()
            val viewModel =
                viewModel(
                    repository { type, reason ->
                        requests += type to reason
                        response.await()
                    },
                )
            val events = mutableListOf<HomeInteractionEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            viewModel.openReport()
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            assertEquals(HomeSheet.ReportType, viewModel.uiState.value.sheet)
            viewModel.selectReportType(AttendanceReportType.EARLY_LEAVE)
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            assertEquals(HomeSheet.ReportReason, viewModel.uiState.value.sheet)
            viewModel.updateReportReason("개인 일정")
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            viewModel.dismissSheet()
            viewModel.updateReportReason("변경")
            assertTrue(viewModel.uiState.value.isSubmitting)
            assertTrue(events.isEmpty())
            assertEquals(HomeSheet.ReportReason, viewModel.uiState.value.sheet)
            response.complete(42)
            advanceUntilIdle()
            assertEquals(listOf(AttendanceReportType.EARLY_LEAVE to "개인 일정"), requests)
            assertEquals(HomeSheet.None, viewModel.uiState.value.sheet)
            assertEquals(listOf(HomeInteractionEvent.ReportCompleted), events)
            assertFalse(viewModel.uiState.value.isSubmitting)
        }

    @Test fun failurePreservesInputAndReasonMatchesServerLengthLimit() =
        runTest {
            var fails = true
            val viewModel =
                viewModel(
                    repository { _, _ ->
                        if (fails) {
                            throw AttendanceException(
                                code = "ATTENDANCE_REPORT_SESSION_CHANGED",
                            )
                        }
                        42
                    },
                )
            val events = mutableListOf<HomeInteractionEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            viewModel.openReport()
            viewModel.selectReportType(AttendanceReportType.LATE)
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            viewModel.updateReportReason("가".repeat(29) + "😀")
            assertEquals("가".repeat(29) + "😀", viewModel.uiState.value.reportReason)
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            assertEquals(
                DesignSystemR.string.home_report_session_changed,
                viewModel.uiState.value.errorResource,
            )
            assertEquals(HomeSheet.ReportReason, viewModel.uiState.value.sheet)
            assertTrue(events.isEmpty())
            fails = false
            viewModel.confirmReport(java.time.LocalDate.of(2099, 1, 1), java.time.LocalTime.NOON)
            assertEquals(listOf(HomeInteractionEvent.ReportCompleted), events)
        }

    @Test
    fun clearedViewModelDoesNotEmitCompletionForALateReportResponse() =
        runTest {
            val response = CompletableDeferred<Long>()
            val viewModel =
                viewModel(repository { _, _ -> withContext(NonCancellable) { response.await() } })
            val store = ViewModelStore().apply { put("report", viewModel) }
            val events = mutableListOf<HomeInteractionEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            viewModel.openReport()
            viewModel.selectReportType(AttendanceReportType.LATE)
            viewModel.confirmReport(LocalDate.of(2099, 1, 1), LocalTime.NOON)
            viewModel.updateReportReason("개인 일정")
            viewModel.confirmReport(LocalDate.of(2099, 1, 1), LocalTime.NOON)
            assertTrue(viewModel.uiState.value.isSubmitting)

            store.clear()
            response.complete(42L)
            advanceUntilIdle()

            assertTrue(events.isEmpty())
            assertEquals(HomeSheet.ReportReason, viewModel.uiState.value.sheet)
            assertFalse(viewModel.uiState.value.isSubmitting)
        }

    @Test
    fun missingOrStartedSessionNeverSubmitsAndPreservesReason() =
        runTest {
            var requests = 0
            val viewModel =
                viewModel(
                    repository { _, _ ->
                        requests++
                        42
                    },
                )
            val date = java.time.LocalDate.of(2026, 11, 21)
            val time = java.time.LocalTime.of(14, 0)
            val start = java.time.Instant.parse("2026-11-21T05:00:00Z")
            viewModel.openReport()
            viewModel.selectReportType(AttendanceReportType.ABSENT)
            viewModel.confirmReport(date, time, start.minusSeconds(1))
            viewModel.updateReportReason("개인 사정")
            viewModel.confirmReport(null, null, start.minusSeconds(1))
            viewModel.confirmReport(date, time, start)
            advanceUntilIdle()
            assertEquals(0, requests)
            assertEquals("개인 사정", viewModel.uiState.value.reportReason)
            assertEquals(DesignSystemR.string.home_report_closed, viewModel.uiState.value.errorResource)
            assertEquals(HomeSheet.ReportReason, viewModel.uiState.value.sheet)
        }

    @Test
    fun restoresExistingReportAndReplacesBothTypesWithoutCreatingAnotherReport() =
        runTest {
            val saved = mutableListOf<Long?>()
            val report =
                CurrentAttendanceReport(
                    123L,
                    setOf(AttendanceReportType.LATE),
                    " 기존 사유 ",
                    Instant.EPOCH,
                )
            val model =
                viewModel(
                    repository(
                        currentReport = { report },
                        save = { id, types, reason ->
                            saved += id
                            assertEquals(setOf(AttendanceReportType.LATE, AttendanceReportType.EARLY_LEAVE), types)
                            assertEquals(" 기존 사유 ", reason)
                            42L
                        },
                    ) { _, _ -> error("must replace") },
                )
            model.openReport()
            advanceUntilIdle()
            assertEquals(" 기존 사유 ", model.uiState.value.reportReason)
            assertEquals(HomeSheet.ReportSummary, model.uiState.value.sheet)
            assertEquals(Instant.EPOCH, model.uiState.value.reportSubmittedAt)
            model.selectReportType(AttendanceReportType.EARLY_LEAVE)
            assertEquals(setOf(AttendanceReportType.LATE), model.uiState.value.selectedReportTypes)
            model.editReport()
            model.selectReportType(AttendanceReportType.EARLY_LEAVE)
            model.confirmReport(LocalDate.of(2099, 1, 1), LocalTime.NOON)
            model.confirmReport(LocalDate.of(2099, 1, 1), LocalTime.NOON)
            advanceUntilIdle()
            assertEquals(listOf(123L), saved)
        }

    @Test
    fun absentIsExclusiveAndFailedLookupCannotCreateADuplicate() =
        runTest {
            var fails = false
            val model =
                viewModel(
                    repository(
                        currentReport = { if (fails) error("offline") else null },
                    ) { _, _ -> error("must not save") },
                )
            model.openReport()
            advanceUntilIdle()
            model.selectReportType(AttendanceReportType.LATE)
            model.selectReportType(AttendanceReportType.EARLY_LEAVE)
            assertEquals(2, model.uiState.value.selectedReportTypes.size)
            model.selectReportType(AttendanceReportType.ABSENT)
            assertEquals(setOf(AttendanceReportType.ABSENT), model.uiState.value.selectedReportTypes)
            model.dismissSheet()
            fails = true
            model.openReport()
            advanceUntilIdle()
            model.selectReportType(AttendanceReportType.LATE)
            model.confirmReport(LocalDate.of(2099, 1, 1), LocalTime.NOON)
            assertEquals(HomeSheet.ReportType, model.uiState.value.sheet)
            assertTrue(model.uiState.value.hasReportLoadError)
            fails = false
            model.retryReport()
            advanceUntilIdle()
            assertFalse(model.uiState.value.hasReportLoadError)
            assertEquals(HomeSheet.ReportType, model.uiState.value.sheet)
        }

    @Test
    fun previousStepPreservesReasonAndOverlengthInputIsNotTruncatedOrSubmitted() =
        runTest {
            var requests = 0
            val model =
                viewModel(
                    repository { _, _ ->
                        requests++
                        42L
                    },
                )
            val date = LocalDate.of(2099, 1, 1)
            val time = LocalTime.NOON
            model.openReport()
            model.selectReportType(AttendanceReportType.LATE)
            model.confirmReport(date, time)
            val reason = "가".repeat(30) + "😀"
            model.updateReportReason(reason)
            assertEquals(reason, model.uiState.value.reportReason)
            assertFalse(model.uiState.value.isReportReasonValid)
            model.confirmReport(date, time)
            assertEquals(0, requests)
            assertEquals(DesignSystemR.string.home_report_invalid, model.uiState.value.errorResource)
            model.previousReportStep()
            assertEquals(HomeSheet.ReportType, model.uiState.value.sheet)
            assertEquals(setOf(AttendanceReportType.LATE), model.uiState.value.selectedReportTypes)
            model.confirmReport(date, time)
            assertEquals(reason, model.uiState.value.reportReason)
        }

    private fun viewModel(repository: AttendanceRepository): HomeInteractionViewModel =
        HomeInteractionViewModel(repository) { error("not location attendance") }

    private fun repository(
        currentReport: suspend () -> CurrentAttendanceReport? = { null },
        save: (suspend (Long?, Set<AttendanceReportType>, String) -> Long)? = null,
        submit: suspend (AttendanceReportType, String) -> Long,
    ) = object : AttendanceRepository {
        override suspend fun fetchCurrentReport() = currentReport()

        override suspend fun saveReport(
            reportId: Long?,
            types: Set<AttendanceReportType>,
            reason: String,
        ): Long = save?.invoke(reportId, types, reason) ?: submitReport(types.single(), reason)

        override suspend fun verifyAttendance(
            sessionId: Long,
            code: Int,
        ) = error("not verification")

        override suspend fun submitReport(
            type: AttendanceReportType,
            reason: String,
        ) = submit(type, reason)
    }
}
