package com.yapp.plus.feature.home.team.verificationfeed

import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.domain.attendance.model.TeamVerificationPost
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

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

    private class FakeFeedRepository : TeamVerificationsRepository {
        val requestedSessions = mutableListOf<Long>()
        var denied = false
        val feed =
            TeamVerificationFeed(
                7,
                "7주차 팀 세션",
                listOf(TeamVerificationPost(1, 4, "App 1팀", null, null, "12.24 12:00", 4, 5, null)),
            )

        override suspend fun fetchCurrentWeekProgress() = error("Unexpected request")

        override suspend fun fetchSessions(generationId: Long) = error("Unexpected request")

        override suspend fun fetchFeed(sessionId: Long): YappResult<TeamVerificationFeed, TeamVerificationFailure> {
            requestedSessions += sessionId
            return if (denied) YappResult.Failure(TeamVerificationFailure.NOT_ELIGIBLE) else YappResult.Success(feed)
        }
    }
}
