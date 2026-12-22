package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringPage
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GatheringReadViewModelTest {
    @Before fun before() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun after() {
        Dispatchers.resetMain()
    }

    @Test fun keepsPagesOnFailureAndDeduplicatesOnRetry() =
        runTest {
            val fake = FakeGatheringRepository()
            var fail = true
            fake.list = { _, cursor ->
                when {
                    cursor == null -> YappResult.Success(GatheringPage(listOf(fake.card), "next"))
                    fail -> YappResult.Failure(GatheringFailure.Unavailable)
                    else ->
                        YappResult.Success(
                            GatheringPage(
                                listOf(
                                    fake.card,
                                    fake.card.copy(id = 2),
                                ),
                                null,
                            ),
                        )
                }
            }
            val vm = GatheringListViewModel(SavedStateHandle(), fake)
            advanceUntilIdle()
            vm.more()
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.page.items.size)
            assertEquals("next", vm.uiState.value.page.nextCursor)
            fail = false
            vm.more()
            advanceUntilIdle()
            assertEquals(
                listOf(1L, 2L),
                vm.uiState.value.page.items
                    .map { it.id },
            )
        }

    @Test fun switchesFilterAndRestoresSelection() =
        runTest {
            val fake = FakeGatheringRepository()
            val saved = SavedStateHandle()
            val vm = GatheringListViewModel(saved, fake)
            advanceUntilIdle()
            vm.select(GatheringFilter.ALL)
            assertTrue(
                vm.uiState.value.page.items
                    .isEmpty(),
            )
            advanceUntilIdle()
            assertEquals(
                GatheringFilter.ALL,
                GatheringListViewModel(
                    saved,
                    fake,
                ).uiState.value.filter,
            )
        }

    @Test fun repeatingCursorStopsPagination() =
        runTest {
            val fake = FakeGatheringRepository()
            fake.list = { _, _ -> YappResult.Success(GatheringPage(listOf(fake.card), "next")) }
            val vm =
                GatheringListViewModel(
                    SavedStateHandle(),
                    fake,
                )
            ;advanceUntilIdle()
            vm.more()
            advanceUntilIdle()
            assertNull(vm.uiState.value.page.nextCursor)
            assertEquals(GatheringFailure.Unavailable, vm.uiState.value.page.failure)
        }

    @Test fun forbiddenRefreshClearsPreviousPostsAndPermission() =
        runTest {
            val fake = FakeGatheringRepository()
            val vm = GatheringDetailViewModel(saved(), fake)
            vm.refresh()
            advanceUntilIdle()
            fake.activity = { YappResult.Failure(GatheringFailure.Forbidden) }
            vm.fetchActivity()
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.activity.items
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.canWrite)
        }

    @Test fun cancelledOldFilterCannotReplaceNewFilter() =
        runTest {
            val fake = FakeGatheringRepository()
            val gate = CompletableDeferred<Unit>()
            fake.list = { filter, _ ->
                if (filter == GatheringFilter.GATHERING) withContext(NonCancellable) { gate.await() }
                YappResult.Success(
                    GatheringPage(
                        listOf(fake.card.copy(id = if (filter == GatheringFilter.ALL) 2 else 1)),
                        null,
                    ),
                )
            }
            val vm = GatheringListViewModel(SavedStateHandle(), fake)
            runCurrent()
            vm.select(GatheringFilter.ALL)
            runCurrent()
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(
                listOf(2L),
                vm.uiState.value.page.items
                    .map { it.id },
            )
        }

    @Test fun refreshStartsANewCursorChain() =
        runTest {
            val fake = FakeGatheringRepository()
            fake.list = { _, cursor ->
                YappResult.Success(GatheringPage(listOf(fake.card), if (cursor == null) "page2" else "page3"))
            }
            val vm = GatheringListViewModel(SavedStateHandle(), fake)
            advanceUntilIdle()
            vm.more()
            advanceUntilIdle()
            vm.refresh()
            advanceUntilIdle()
            assertEquals("page2", vm.uiState.value.page.nextCursor)
            assertNull(vm.uiState.value.page.failure)
        }

    @Test fun deletedGatheringClearsWeeksAndPosts() =
        runTest {
            val fake = FakeGatheringRepository()
            val vm = GatheringDetailViewModel(saved(), fake)
            vm.refresh()
            advanceUntilIdle()
            assertFalse(
                vm.uiState.value.weeks
                    .isEmpty(),
            )
            fake.activity = { YappResult.Failure(GatheringFailure.NotFound) }
            vm.fetchActivity()
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.weeks
                    .isEmpty(),
            )
            assertTrue(
                vm.uiState.value.activity.items
                    .isEmpty(),
            )
            assertNull(vm.uiState.value.activity.nextCursor)
            assertFalse(vm.uiState.value.canWrite)
        }

    private fun saved() = SavedStateHandle(mapOf("id" to 1L, "postId" to 7L))
}
