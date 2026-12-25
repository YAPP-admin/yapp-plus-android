package com.yapp.plus.feature.home.team.verifications

import com.yapp.plus.domain.profile.model.MembershipStatus
import com.yapp.plus.domain.profile.model.UserMembership
import com.yapp.plus.domain.profile.model.UserProfile
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TeamVerificationsBannerViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun currentPlayerAndStaffCanSeeBannerWithoutPhotoProgressRequest() =
        runTest {
            for (status in listOf(MembershipStatus.PLAYER, MembershipStatus.STAFF)) {
                val schedule = FakeScheduleRepository()
                val viewModel = TeamVerificationsBannerViewModel(profile(status, 29), schedule)
                assertFalse(viewModel.uiState.value)
                viewModel.refresh()
                assertTrue(viewModel.uiState.value)
                assertEquals(1, schedule.calls)
            }
        }

    @Test
    fun hidesForNonMembersWithoutFetchingGenerationSchedule() =
        runTest {
            val schedule = FakeScheduleRepository()
            for (status in MembershipStatus.entries - setOf(MembershipStatus.PLAYER, MembershipStatus.STAFF)) {
                val viewModel = TeamVerificationsBannerViewModel(profile(status, 29), schedule)
                viewModel.refresh()
                assertFalse(viewModel.uiState.value)
            }
            TeamVerificationsBannerViewModel(profile(MembershipStatus.PLAYER, 0), schedule).refresh()
            val noMembership = UserProfileReadRepository { UserProfile(1, "테스트", null) }
            TeamVerificationsBannerViewModel(noMembership, schedule).refresh()
            assertEquals(0, schedule.calls)
        }

    @Test
    fun hidesForPastGenerationAndWhenActiveGenerationCannotBeVerified() =
        runTest {
            val schedule = FakeScheduleRepository()
            val viewModel = TeamVerificationsBannerViewModel(profile(MembershipStatus.STAFF, 28), schedule)
            viewModel.refresh()
            assertFalse(viewModel.uiState.value)
            schedule.result = YappResult.Failure(ScheduleFailure.NoActiveGeneration)
            val current = TeamVerificationsBannerViewModel(profile(MembershipStatus.PLAYER, 29), schedule)
            current.refresh()
            assertFalse(current.uiState.value)
        }

    @Test
    fun hidesOnProfileFailureAndRecoversOnNextRefresh() =
        runTest {
            var fail = true
            val schedule = FakeScheduleRepository()
            val viewModel =
                TeamVerificationsBannerViewModel(
                    UserProfileReadRepository {
                        if (fail) error("Profile unavailable")
                        profile(MembershipStatus.PLAYER, 29).fetchProfile()
                    },
                    schedule,
                )
            viewModel.refresh()
            assertFalse(viewModel.uiState.value)
            assertEquals(0, schedule.calls)
            fail = false
            viewModel.refresh()
            assertTrue(viewModel.uiState.value)
            fail = true
            viewModel.refresh()
            assertFalse(viewModel.uiState.value)
        }

    private fun profile(
        status: MembershipStatus,
        generationId: Long,
    ) = UserProfileReadRepository {
        UserProfile(1, "테스트", UserMembership(status, generationId, 29, null))
    }

    private class FakeScheduleRepository : SessionScheduleRepository {
        var calls = 0
        var result: YappResult<CurrentGenerationSchedule, ScheduleFailure> =
            YappResult.Success(CurrentGenerationSchedule(29, 29, emptyList()))

        override suspend fun fetchCurrentWeekSchedule() = error("Home already has this data")

        override suspend fun fetchCurrentGenerationSchedule(): YappResult<CurrentGenerationSchedule, ScheduleFailure> {
            calls += 1
            return result
        }
    }
}
