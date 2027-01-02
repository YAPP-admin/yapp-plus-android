package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipationFailure
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
            assertEquals(ImpromptuDetailAction.Join, (vm.uiState.value.screen as ImpromptuDetailState.Content).action)
        }

    @Test fun joinRequiresConfirmationPreventsDuplicatesAndRefreshesServerMembershipAndChat() =
        runTest {
            val repo = FakeImpromptuRepository()
            val commands = FakeImpromptuParticipationRepository()
            val gate = CompletableDeferred<Unit>()
            commands.join = {
                gate.await()
                repo.members = {
                    YappResult.Success(
                        ImpromptuFeatureFixtures.people.copy(
                            participantCount = 32,
                            participants =
                                listOf(
                                    ImpromptuFeatureFixtures.host,
                                    ImpromptuFeatureFixtures.me,
                                ),
                        ),
                    )
                }
                repo.detail =
                    {
                        YappResult.Success(
                            ImpromptuFeatureFixtures.detail.copy(openChatUrl = "raw-link"),
                        )
                    }
                YappResult.Success(Unit)
            }
            val vm = model(repo, commands)
            advanceUntilIdle()
            vm.requestAction(ImpromptuDetailAction.Join)
            assertEquals(0, commands.joined)
            assertEquals(ImpromptuDetailAction.Join, vm.uiState.value.pendingAction)
            vm.confirmAction()
            vm.confirmAction()
            vm.requestAction(ImpromptuDetailAction.Join)
            runCurrent()
            assertEquals(1, commands.joined)
            assertFalse((vm.uiState.value.screen as ImpromptuDetailState.Content).isActionEnabled)
            gate.complete(Unit)
            advanceUntilIdle()
            val content = vm.uiState.value.screen as ImpromptuDetailState.Content
            assertEquals(ImpromptuDetailAction.Cancel, content.action)
            assertEquals("raw-link", content.detail.openChatUrl)
            assertEquals(32, (content.members as ImpromptuMembersState.Content).participantCount)
            assertEquals(2, repo.detailCalls)
            assertEquals(2, repo.memberCalls)
        }

    @Test fun cancellationClearsChatDuringRequestThenUsesRefreshedServerState() =
        runTest {
            val repo = FakeImpromptuRepository()
            val commands = FakeImpromptuParticipationRepository()
            repo.detail =
                {
                    YappResult.Success(
                        ImpromptuFeatureFixtures.detail.copy(openChatUrl = "raw-link"),
                    )
                }
            repo.members = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.people.copy(
                        participants =
                            listOf(
                                ImpromptuFeatureFixtures.host,
                                ImpromptuFeatureFixtures.me,
                            ),
                    ),
                )
            }
            commands.cancel = {
                repo.detail = { YappResult.Success(ImpromptuFeatureFixtures.detail) }
                repo.members = { YappResult.Success(ImpromptuFeatureFixtures.people) }
                YappResult.Success(Unit)
            }
            val vm = model(repo, commands)
            advanceUntilIdle()
            vm.requestAction(ImpromptuDetailAction.Cancel)
            vm.dismissAction()
            assertEquals(0, commands.cancelled)
            vm.requestAction(ImpromptuDetailAction.Cancel)
            vm.confirmAction()
            assertNull(
                vm.uiState.value.detail
                    ?.openChatUrl,
            )
            advanceUntilIdle()
            assertEquals(1, commands.cancelled)
            assertEquals(
                ImpromptuDetailAction.Join,
                (vm.uiState.value.screen as ImpromptuDetailState.Content).action,
            )
            assertNull(
                vm.uiState.value.detail
                    ?.openChatUrl,
            )
        }

    @Test fun hostCannotStartCancellationAndClosedConflictRefreshesWithoutAutomaticRetry() =
        runTest {
            val repo = FakeImpromptuRepository()
            val commands = FakeImpromptuParticipationRepository()
            repo.members = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.people.copy(
                        participants = listOf(ImpromptuFeatureFixtures.host.copy(isMe = true)),
                    ),
                )
            }
            val vm = model(repo, commands)
            advanceUntilIdle()
            vm.requestAction(ImpromptuDetailAction.Cancel)
            vm.confirmAction()
            assertNull(vm.uiState.value.pendingAction)
            assertEquals(0, commands.cancelled)
            repo.members = { YappResult.Success(ImpromptuFeatureFixtures.people) }
            vm.fetchMembers()
            advanceUntilIdle()
            commands.join = {
                repo.detail = {
                    YappResult.Success(
                        ImpromptuFeatureFixtures.detail.copy(
                            card = ImpromptuFeatureFixtures.card.copy(isRecruiting = false),
                        ),
                    )
                }
                YappResult.Failure(ImpromptuParticipationFailure.RecruitmentClosed)
            }
            vm.requestAction(ImpromptuDetailAction.Join)
            vm.confirmAction()
            advanceUntilIdle()
            assertEquals(1, commands.joined)
            assertFalse((vm.uiState.value.screen as ImpromptuDetailState.Content).isActionEnabled)
            vm.requestAction(ImpromptuDetailAction.Join)
            vm.confirmAction()
            advanceUntilIdle()
            assertEquals(1, commands.joined)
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
            assertEquals(ImpromptuDetailAction.Join, content.action)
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
            val vm =
                ImpromptuDetailViewModel(
                    SavedStateHandle(mapOf("id" to 0L)),
                    repo,
                    FakeImpromptuParticipationRepository(),
                )
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertEquals(0, repo.detailCalls)
            assertEquals(0, repo.memberCalls)
        }

    @Test fun mutationBlocksReadsAndPhotoRecoveryUntilServerRefresh() =
        runTest {
            val repo = FakeImpromptuRepository()
            val commands = FakeImpromptuParticipationRepository()
            val gate = CompletableDeferred<Unit>()
            commands.join = {
                gate.await()
                YappResult.Success(Unit)
            }
            val vm = model(repo, commands)
            advanceUntilIdle()
            vm.requestAction(ImpromptuDetailAction.Join)
            vm.confirmAction()
            runCurrent()
            vm.refresh()
            vm.fetchDetail()
            vm.fetchMembers()
            vm.photoFailed(ImpromptuFeatureFixtures.IMAGE)
            advanceUntilIdle()
            assertEquals(1, repo.detailCalls)
            assertEquals(1, repo.memberCalls)
            assertEquals(0, repo.imageCalls)
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(2, repo.detailCalls)
            assertEquals(2, repo.memberCalls)
        }

    @Test fun revokedWriteClearsOldDetailAndRechecksWithoutRetryingMutation() =
        runTest {
            val repo = FakeImpromptuRepository()
            val commands = FakeImpromptuParticipationRepository()
            val gate = CompletableDeferred<Unit>()
            commands.join = { YappResult.Failure(ImpromptuParticipationFailure.Forbidden) }
            val vm = model(repo, commands)
            advanceUntilIdle()
            repo.detail = {
                gate.await()
                YappResult.Failure(ImpromptuFailure.Forbidden)
            }
            repo.members = {
                gate.await()
                YappResult.Failure(ImpromptuFailure.Forbidden)
            }
            vm.requestAction(ImpromptuDetailAction.Join)
            vm.confirmAction()
            runCurrent()
            assertNull(vm.uiState.value.detail)
            assertNull(vm.uiState.value.coverUrl)
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(ImpromptuDetailState.Error, vm.uiState.value.screen)
            assertEquals(1, commands.joined)
        }

    private fun model(
        repo: FakeImpromptuRepository,
        commands: FakeImpromptuParticipationRepository = FakeImpromptuParticipationRepository(),
    ) = ImpromptuDetailViewModel(
        SavedStateHandle(mapOf("id" to ImpromptuFeatureFixtures.ID)),
        repo,
        commands,
    )
}
