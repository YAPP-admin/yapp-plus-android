package com.yapp.plus.feature.home.team.verifications

import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.model.TeamVerificationProgress
import com.yapp.plus.domain.attendance.model.TeamVerificationSession
import com.yapp.plus.domain.attendance.model.TeamVerificationThumbnail
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class TeamVerificationListViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun returningFromDetailWithValidPhotosDoesNotFetchAgain() =
        runTest {
            val repository = FakeVerificationRepository()
            val schedule = FakeScheduleRepository()
            val viewModel = TeamVerificationListViewModel(repository, schedule)
            val before = viewModel.uiState.value

            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:01:00Z"))
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:02:00Z"))

            assertEquals(1, schedule.calls)
            assertEquals(1, repository.progressCalls)
            assertEquals(1, repository.sessionsCalls)
            assertEquals(before, viewModel.uiState.value)
        }

    @Test
    fun expiredPhotosRefreshOnlySessionsAndRetainProgress() =
        runTest {
            val repository = FakeVerificationRepository()
            val schedule = FakeScheduleRepository()
            val viewModel = TeamVerificationListViewModel(repository, schedule)
            val before = (viewModel.uiState.value as AttendanceUiState.Content).value
            repository.expiresAt = Instant.parse("2026-12-24T04:10:00Z")

            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:05:00Z"))
            val after = (viewModel.uiState.value as AttendanceUiState.Content).value

            assertEquals(1, schedule.calls)
            assertEquals(1, repository.progressCalls)
            assertEquals(2, repository.sessionsCalls)
            assertEquals(before.progress, after.progress)
            assertEquals(
                repository.expiresAt,
                after.sessions
                    .single()
                    .photos
                    .single()
                    .image
                    ?.expiresAt,
            )
        }

    @Test
    fun imageFailureAutomaticallyRetriesOnlyOnceUntilManualRefresh() =
        runTest {
            val repository = FakeVerificationRepository()
            val viewModel = TeamVerificationListViewModel(repository, FakeScheduleRepository())
            val photo =
                (viewModel.uiState.value as AttendanceUiState.Content)
                    .value.sessions
                    .single()
                    .photos
                    .single()

            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:05:01Z"))
            assertEquals(2, repository.sessionsCalls)

            viewModel.refresh()
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(4, repository.sessionsCalls)
        }

    @Test
    fun staleFailureDoesNotRefreshReplacedUrl() =
        runTest {
            val repository = FakeVerificationRepository()
            val viewModel = TeamVerificationListViewModel(repository, FakeScheduleRepository())
            val photo =
                (viewModel.uiState.value as AttendanceUiState.Content)
                    .value.sessions
                    .single()
                    .photos
                    .single()

            repository.expiresAt = Instant.parse("2026-12-24T04:10:00Z")
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)

            assertEquals(2, repository.sessionsCalls)
        }

    @Test
    fun failedRecoveryIsLoadingUntilItFinishesAndForegroundRetries() =
        runTest {
            val repository = FakeVerificationRepository()
            val viewModel = TeamVerificationListViewModel(repository, FakeScheduleRepository())
            val before = viewModel.uiState.value
            repository.responseGate = CompletableDeferred()
            repository.failure = TeamVerificationFailure.UNAVAILABLE
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:06:00Z"))
            assertTrue(viewModel.isRecoveringPhotos.value)
            assertEquals(before, viewModel.uiState.value)
            repository.responseGate?.complete(Unit)
            assertFalse(viewModel.isRecoveringPhotos.value)
            assertEquals(before, viewModel.uiState.value)
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:06:01Z"))
            assertEquals(2, repository.sessionsCalls)

            repository.failure = null
            repository.expiresAt = Instant.parse("2026-12-24T04:11:00Z")
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:06:02Z"), retryOnResume = true)
            assertEquals(3, repository.sessionsCalls)
            assertFalse(viewModel.isRecoveringPhotos.value)
            assertEquals(2, viewModel.imageRevision.value)
        }

    @Test
    fun sameUrlRecoveryRestartsImageEvenIfResponseIsUnchanged() =
        runTest {
            val repository = FakeVerificationRepository()
            val viewModel = TeamVerificationListViewModel(repository, FakeScheduleRepository())
            val before = viewModel.uiState.value
            val revision = viewModel.imageRevision.value
            val photo =
                (before as AttendanceUiState.Content)
                    .value.sessions
                    .single()
                    .photos
                    .single()
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(before, viewModel.uiState.value)
            assertEquals(revision + 1, viewModel.imageRevision.value)
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(2, repository.sessionsCalls)
        }

    private class FakeScheduleRepository : SessionScheduleRepository {
        var calls = 0

        override suspend fun fetchCurrentWeekSchedule() = error("Unexpected request")

        override suspend fun fetchCurrentGenerationSchedule(): YappResult<CurrentGenerationSchedule, Nothing> {
            calls += 1
            return YappResult.Success(CurrentGenerationSchedule(29, 29, emptyList()))
        }
    }

    private class FakeVerificationRepository : TeamVerificationsRepository {
        var progressCalls = 0
        var sessionsCalls = 0
        var responseGate: CompletableDeferred<Unit>? = null
        var failure: TeamVerificationFailure? = null
        var expiresAt: Instant = Instant.parse("2026-12-24T04:05:00Z")

        override suspend fun fetchCurrentWeekProgress(): YappResult<TeamVerificationProgress, Nothing> {
            progressCalls += 1
            return YappResult.Success(TeamVerificationProgress(7, "7주차", 1, 1, emptyList()))
        }

        override suspend fun fetchSessions(
            generationId: Long,
        ): YappResult<List<TeamVerificationSession>, TeamVerificationFailure> {
            sessionsCalls += 1
            assertEquals(29L, generationId)
            responseGate?.await()
            failure?.let { return YappResult.Failure(it) }
            return YappResult.Success(
                listOf(
                    TeamVerificationSession(
                        7,
                        "7주차",
                        listOf(
                            TeamVerificationThumbnail(
                                1,
                                1,
                                "App 1팀",
                                TeamAttendancePhotoImage("https://example.test/photo", expiresAt),
                            ),
                        ),
                    ),
                ),
            )
        }

        override suspend fun fetchFeed(sessionId: Long) = error("Unexpected request")
    }
}
