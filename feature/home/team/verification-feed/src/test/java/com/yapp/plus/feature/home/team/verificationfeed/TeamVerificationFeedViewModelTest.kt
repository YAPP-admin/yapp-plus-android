package com.yapp.plus.feature.home.team.verificationfeed

import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.domain.attendance.model.TeamVerificationPost
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class TeamVerificationFeedViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun fetchesOnlySelectedSessionFeed() =
        runTest {
            val repository = FakeFeedRepository()
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.refresh(7)
            assertEquals(listOf(7L), repository.requestedSessions)
            assertEquals(AttendanceUiState.Content(repository.feed), viewModel.uiState.value)
        }

    @Test
    fun permissionDeniedIsInactive() =
        runTest {
            val repository = FakeFeedRepository().apply { denied = true }
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.refresh(7)
            assertEquals(AttendanceUiState.Inactive, viewModel.uiState.value)
        }

    @Test
    fun restoredFeedDoesNotRefetchUnlessImageExpires() =
        runTest {
            val repository = FakeFeedRepository()
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.load(7)
            viewModel.load(7)
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:01:00Z"))
            assertEquals(listOf(7L), repository.requestedSessions)

            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:06:00Z"))
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:06:01Z"))
            assertEquals(listOf(7L, 7L), repository.requestedSessions)
        }

    @Test
    fun photoErrorIsBoundedAndManualRetryReenablesRecovery() =
        runTest {
            val repository = FakeFeedRepository()
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.load(7)
            val photo = repository.feed.items.single()
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(2, repository.requestedSessions.size)

            viewModel.refresh(7)
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(4, repository.requestedSessions.size)
        }

    @Test
    fun approvalRevokedDuringPhotoRecoveryClearsFeed() =
        runTest {
            val repository = FakeFeedRepository()
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.load(7)
            val photo = repository.feed.items.single()
            repository.denied = true
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(AttendanceUiState.Inactive, viewModel.uiState.value)
        }

    @Test
    fun failedRecoveryUsesLoadingThenForegroundCanRetrySameUrl() =
        runTest {
            val repository = FakeFeedRepository()
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.load(7)
            val photo = repository.feed.items.single()
            val before = viewModel.uiState.value
            val revision = viewModel.imageRevision.value
            repository.responseGate = CompletableDeferred()
            repository.unavailable = true
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertTrue(viewModel.isRecoveringPhotos.value)
            assertEquals(before, viewModel.uiState.value)
            repository.responseGate?.complete(Unit)
            assertFalse(viewModel.isRecoveringPhotos.value)
            assertEquals(revision, viewModel.imageRevision.value)

            repository.unavailable = false
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:01:00Z"))
            assertEquals(2, repository.requestedSessions.size)
            viewModel.refreshExpiredPhotos(Instant.parse("2026-12-24T04:01:00Z"), retryOnResume = true)
            assertEquals(3, repository.requestedSessions.size)
            assertEquals(revision + 1, viewModel.imageRevision.value)
            assertFalse(viewModel.isRecoveringPhotos.value)
        }

    @Test
    fun recoverySuccessWithSameUrlRestartsImageAndDoesNotLoop() =
        runTest {
            val repository = FakeFeedRepository()
            val viewModel = TeamVerificationFeedViewModel(repository)
            viewModel.load(7)
            val photo = repository.feed.items.single()
            val before = viewModel.uiState.value
            val revision = viewModel.imageRevision.value
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(before, viewModel.uiState.value)
            assertEquals(revision + 1, viewModel.imageRevision.value)
            viewModel.onPhotoUnavailable(photo.photoId, photo.image)
            assertEquals(2, repository.requestedSessions.size)
        }

    private class FakeFeedRepository : TeamVerificationsRepository {
        val requestedSessions = mutableListOf<Long>()
        var denied = false
        var unavailable = false
        var responseGate: CompletableDeferred<Unit>? = null
        val feed =
            TeamVerificationFeed(
                7,
                "7주차 팀 세션",
                listOf(
                    TeamVerificationPost(
                        1,
                        4,
                        "App 1팀",
                        null,
                        null,
                        "12.24 12:00",
                        4,
                        5,
                        TeamAttendancePhotoImage("https://example.test/photo", Instant.parse("2026-12-24T04:05:00Z")),
                    ),
                ),
            )

        override suspend fun fetchCurrentWeekProgress() = error("Unexpected request")

        override suspend fun fetchSessions(generationId: Long) = error("Unexpected request")

        override suspend fun fetchFeed(sessionId: Long): YappResult<TeamVerificationFeed, TeamVerificationFailure> {
            requestedSessions += sessionId
            responseGate?.await()
            return when {
                denied -> YappResult.Failure(TeamVerificationFailure.NOT_ELIGIBLE)
                unavailable -> YappResult.Failure(TeamVerificationFailure.UNAVAILABLE)
                else -> YappResult.Success(feed)
            }
        }
    }
}
