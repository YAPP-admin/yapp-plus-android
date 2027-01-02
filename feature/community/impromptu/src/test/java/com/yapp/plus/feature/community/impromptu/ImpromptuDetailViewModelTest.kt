package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ImpromptuDetailViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun memberFailureRetainsDetailAndRetriesIndependentlyWithoutInventingGeneration() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.members = { YappResult.Failure(ImpromptuFailure.Unavailable) }
            val vm = model(repo)
            advanceUntilIdle()
            val failed = vm.uiState.value.screen as ImpromptuDetailState.Content
            assertEquals("title", failed.detail.card.title)
            assertEquals(ImpromptuMembersState.Error, failed.members)
            assertNull(failed.action)
            repo.members = { YappResult.Success(ImpromptuFeatureFixtures.people) }
            vm.fetchMembers()
            advanceUntilIdle()
            assertEquals(1, repo.detailCalls)
            assertEquals(2, repo.memberCalls)
            val people = vm.uiState.value.members as ImpromptuMembersState.Content
            assertTrue(people.members.all { it.generationNumber == null })
            assertNull((vm.uiState.value.screen as ImpromptuDetailState.Content).action)
        }

    @Test fun imageRecoveryIsBoundedAndIgnoresOldCallbacks() =
        runTest {
            val repo = FakeImpromptuRepository()
            val vm = model(repo)
            advanceUntilIdle()
            vm.photoFailed("stale-url")
            vm.photoFailed(ImpromptuFeatureFixtures.IMAGE)
            vm.photoFailed(ImpromptuFeatureFixtures.IMAGE)
            advanceUntilIdle()
            assertEquals(ImpromptuFeatureFixtures.NEW_IMAGE, vm.uiState.value.coverUrl)
            vm.photoFailed(ImpromptuFeatureFixtures.NEW_IMAGE)
            advanceUntilIdle()
            assertEquals(1, repo.imageCalls)
            vm.fetchDetail()
            advanceUntilIdle()
            repo.image = { YappResult.Failure(ImpromptuFailure.Forbidden) }
            vm.photoFailed(ImpromptuFeatureFixtures.IMAGE)
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertNull(vm.uiState.value.detail)
        }

    @Test fun cancelledReadCannotOverwriteNewerDetail() =
        runTest {
            val repo = FakeImpromptuRepository()
            val old = CompletableDeferred<YappResult<ImpromptuDetail, ImpromptuFailure>>()
            repo.detail = { withContext(NonCancellable) { old.await() } }
            val vm = model(repo)
            runCurrent()
            repo.detail = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.detail.copy(
                        card = ImpromptuFeatureFixtures.card.copy(title = "new"),
                    ),
                )
            }
            vm.fetchDetail()
            advanceUntilIdle()
            old.complete(YappResult.Success(ImpromptuFeatureFixtures.detail))
            advanceUntilIdle()
            assertEquals(
                "new",
                vm.uiState.value.detail
                    ?.card
                    ?.title,
            )
        }

    @Test fun revokedMemberAccessCancelsOutstandingDetailAndClearsPreviousContent() =
        runTest {
            val repo = FakeImpromptuRepository()
            val vm = model(repo)
            advanceUntilIdle()
            val old = CompletableDeferred<YappResult<ImpromptuDetail, ImpromptuFailure>>()
            repo.detail = { withContext(NonCancellable) { old.await() } }
            repo.members = { YappResult.Failure(ImpromptuFailure.Forbidden) }
            vm.refresh()
            runCurrent()
            old.complete(YappResult.Success(ImpromptuFeatureFixtures.detail))
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertNull(vm.uiState.value.detail)
            assertNull(vm.uiState.value.coverUrl)
            assertEquals(ImpromptuMembersState.Error, vm.uiState.value.members)
            repo.detail = { YappResult.Success(ImpromptuFeatureFixtures.detail) }
            vm.fetchDetail()
            advanceUntilIdle()
            val recovered = vm.uiState.value.screen as ImpromptuDetailState.Content
            assertEquals(ImpromptuMembersState.Error, recovered.members)
            assertNull(recovered.action)
            repo.members = { YappResult.Success(ImpromptuFeatureFixtures.people) }
            vm.fetchMembers()
            advanceUntilIdle()
            val content = vm.uiState.value.screen as ImpromptuDetailState.Content
            assertNull(content.action)
        }

    @Test fun detailFailureRetriesOnlyDetailAndDoesNotRetainStaleImage() =
        runTest {
            val repo = FakeImpromptuRepository()
            val vm = model(repo)
            advanceUntilIdle()
            repo.detail = { YappResult.Failure(ImpromptuFailure.Unavailable) }
            vm.fetchDetail()
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertNull(vm.uiState.value.coverUrl)
            vm.photoFailed(null)
            advanceUntilIdle()
            assertEquals(0, repo.imageCalls)
            repo.detail = { YappResult.Success(ImpromptuFeatureFixtures.detail) }
            vm.fetchDetail()
            advanceUntilIdle()
            assertEquals(3, repo.detailCalls)
            assertEquals(1, repo.memberCalls)
            assertTrue(vm.uiState.value.screen is ImpromptuDetailState.Content)
        }

    @Test fun missingThumbnailRequestsReplacementOnceAndResumeRefreshesBothReads() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.detail = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.detail.copy(
                        card = ImpromptuFeatureFixtures.card.copy(thumbnailUrl = null),
                    ),
                )
            }
            val vm = model(repo)
            advanceUntilIdle()
            assertEquals(ImpromptuFeatureFixtures.NEW_IMAGE, vm.uiState.value.coverUrl)
            assertEquals(1, repo.imageCalls)
            vm.onVisible()
            advanceUntilIdle()
            assertEquals(1, repo.detailCalls)
            vm.onVisible()
            advanceUntilIdle()
            assertEquals(2, repo.detailCalls)
            assertEquals(2, repo.memberCalls)
            assertEquals(2, repo.imageCalls)
        }

    @Test fun revokedDetailCancelsOutstandingMemberRead() =
        runTest {
            val repo = FakeImpromptuRepository()
            val vm = model(repo)
            advanceUntilIdle()
            val old = CompletableDeferred<YappResult<ImpromptuParticipants, ImpromptuFailure>>()
            repo.members = { withContext(NonCancellable) { old.await() } }
            vm.fetchMembers()
            runCurrent()
            repo.detail = { YappResult.Failure(ImpromptuFailure.NotFound) }
            vm.fetchDetail()
            runCurrent()
            old.complete(YappResult.Success(ImpromptuFeatureFixtures.people))
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertEquals(ImpromptuMembersState.Error, vm.uiState.value.members)
            assertNull(vm.uiState.value.detail)
        }

    @Test fun invalidRouteIdDoesNotRequestServer() =
        runTest {
            val repo = FakeImpromptuRepository()
            val vm = ImpromptuDetailViewModel(SavedStateHandle(mapOf("id" to 0L)), repo)
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertEquals(0, repo.detailCalls)
            assertEquals(0, repo.memberCalls)
        }

    private fun model(repo: FakeImpromptuRepository) =
        ImpromptuDetailViewModel(
            SavedStateHandle(mapOf("id" to ImpromptuFeatureFixtures.ID)),
            repo,
        )
}
