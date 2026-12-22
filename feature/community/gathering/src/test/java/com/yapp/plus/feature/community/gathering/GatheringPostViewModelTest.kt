package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.gathering.model.GatheringActivity
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringWeek
import com.yapp.plus.domain.profile.model.UserProfile
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GatheringPostViewModelTest {
    @Before fun before() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun after() {
        Dispatchers.resetMain()
    }

    @Test fun commentFailureDoesNotReplacePost() =
        runTest {
            val fake = FakeGatheringRepository()
            fake.comments = { YappResult.Failure(GatheringFailure.Unavailable) }
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            assertNotNull(vm.uiState.value.post)
            assertEquals(
                GatheringFailure.Unavailable,
                vm.uiState.value.comments.failure,
            )
        }

    @Test fun failedLikePreservesCountAndIgnoresDuplicateInput() =
        runTest {
            val fake = FakeGatheringRepository()
            val gate = CompletableDeferred<Unit>()
            fake.like = {
                gate.await()
                YappResult.Failure(GatheringFailure.Closed)
            }
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            vm.changeLike()
            vm.changeLike()
            runCurrent()
            vm.changeLike()
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(1, fake.likes)
            assertEquals(
                4L,
                vm.uiState.value.post
                    ?.likeCount,
            )
            assertEquals(GatheringFailure.Closed, vm.uiState.value.actionFailure)
        }

    @Test fun deletingLastPostClearsDetailAndActivityRefreshReadsServerStamp() =
        runTest {
            val fake = FakeGatheringRepository()
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.canDelete)
            fake.deletion = {
                fake.activity = {
                    YappResult.Success(
                        GatheringActivity(
                            listOf(
                                GatheringWeek(
                                    2,
                                    false,
                                ),
                            ),
                            true,
                            emptyList(),
                            null,
                        ),
                    )
                }
                ;YappResult.Success(Unit)
            }
            vm.deletePost()
            vm.deletePost()
            advanceUntilIdle()
            assertEquals(
                1,
                fake.deletes,
            )
            assertTrue(vm.uiState.value.isDeleted)
            assertNull(vm.uiState.value.post)
            val detail = GatheringDetailViewModel(saved(), fake)
            detail.refresh()
            advanceUntilIdle()
            assertFalse(
                detail.uiState.value.weeks
                    .single()
                    .isCompleted,
            )
        }

    @Test fun nonAuthorCannotDelete() =
        runTest {
            val fake = FakeGatheringRepository()
            val vm = postVm(fake, 8)
            vm.refresh()
            advanceUntilIdle()
            vm.deletePost()
            advanceUntilIdle()
            assertEquals(0, fake.deletes)
        }

    @Test fun readOnlyActivityDisablesDeleteForAuthor() =
        runTest {
            val fake = FakeGatheringRepository()
            fake.activity = {
                YappResult.Success(
                    GatheringActivity(
                        emptyList(),
                        false,
                        listOf(fake.post),
                        null,
                    ),
                )
            }
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            vm.deletePost()
            advanceUntilIdle()
            assertEquals(
                0,
                fake.deletes,
            )
        }

    @Test fun imageFailureRefreshesOnceThenOffersManualRetry() =
        runTest {
            val fake = FakeGatheringRepository()
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            vm.imageFailed()
            advanceUntilIdle()
            vm.imageFailed()
            advanceUntilIdle()
            assertEquals(2, fake.detailCalls)
            assertTrue(vm.uiState.value.imageFailure)
            vm.retryImage()
            advanceUntilIdle()
            assertEquals(3, fake.detailCalls)
        }

    @Test fun revokedCommentReadPermissionHidesOldPost() =
        runTest {
            val fake = FakeGatheringRepository()
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            fake.comments = { YappResult.Failure(GatheringFailure.Forbidden) }
            vm.fetchComments()
            advanceUntilIdle()
            assertNull(vm.uiState.value.post)
            assertEquals(GatheringFailure.Forbidden, vm.uiState.value.failure)
        }

    @Test fun forbiddenCommentsPreventDelayedPostFromRestoringContent() =
        runTest {
            val fake = FakeGatheringRepository()
            val gate = CompletableDeferred<Unit>()
            fake.detail = {
                gate.await()
                YappResult.Success(fake.post)
            }
            fake.comments = { YappResult.Failure(GatheringFailure.Forbidden) }
            val vm = postVm(fake)
            vm.refresh()
            runCurrent()
            assertNull(vm.uiState.value.post)
            gate.complete(Unit)
            advanceUntilIdle()
            assertNull(vm.uiState.value.post)
            assertEquals(GatheringFailure.Forbidden, vm.uiState.value.failure)
            assertFalse(vm.uiState.value.canDelete)
            assertFalse(vm.uiState.value.isLoading)
        }

    @Test fun failedDeletionStopsCancelledCommentLoading() =
        runTest {
            val fake = FakeGatheringRepository()
            val gate = CompletableDeferred<Unit>()
            fake.comments = {
                gate.await()
                YappResult.Success(
                    com.yapp.plus.domain.gathering.model
                        .GatheringComments(emptyList(), null),
                )
            }
            fake.deletion = { YappResult.Failure(GatheringFailure.Unavailable) }
            val vm = postVm(fake)
            vm.refresh()
            runCurrent()
            assertTrue(vm.uiState.value.comments.isLoading)
            vm.deletePost()
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isDeleting)
            assertFalse(vm.uiState.value.comments.isLoading)
            assertEquals(GatheringFailure.Unavailable, vm.uiState.value.actionFailure)
            assertNotNull(vm.uiState.value.post)
        }

    @Test fun refreshClearsPreviouslyHandledActionFailure() =
        runTest {
            val fake = FakeGatheringRepository()
            fake.like = { YappResult.Failure(GatheringFailure.Unavailable) }
            val vm = postVm(fake)
            vm.refresh()
            advanceUntilIdle()
            vm.changeLike()
            advanceUntilIdle()
            assertEquals(GatheringFailure.Unavailable, vm.uiState.value.actionFailure)
            vm.refresh()
            advanceUntilIdle()
            assertNull(vm.uiState.value.actionFailure)
        }

    private fun saved() = SavedStateHandle(mapOf("id" to 1L, "postId" to 7L))

    private fun postVm(
        fake: FakeGatheringRepository,
        userId: Long = 3,
    ) = GatheringPostViewModel(
        saved(),
        fake,
        object : UserProfileReadRepository {
            override suspend fun fetchProfile() =
                UserProfile(
                    userId,
                    "이름",
                    null,
                )
        },
    )
}
