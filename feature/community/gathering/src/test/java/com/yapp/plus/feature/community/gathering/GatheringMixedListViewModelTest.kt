package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListPage
import com.yapp.plus.domain.gathering.model.ImpromptuCard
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
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class GatheringMixedListViewModelTest {
    private val gathering = FakeGatheringRepository().card
    private val today =
        ImpromptuCard(
            id = gathering.id,
            title = "today",
            body = "body",
            thumbnailUrl = null,
            startsDate = LocalDate.now(),
            startsTime = null,
            isRecruiting = true,
            participantCount = 32,
            capacity = 2,
        )

    @Before fun before() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun after() {
        Dispatchers.resetMain()
    }

    @Test fun preservesTodayAndServerOrderWithDistinctKeysForIdenticalIds() =
        runTest {
            val repository = FakeGatheringListRepository()
            repository.fetch = { _, cursor ->
                val items =
                    if (cursor == null) {
                        listOf(today, gathering)
                    } else {
                        listOf(today, gathering.copy(id = 2))
                    }
                YappResult.Success(GatheringListPage(items, if (cursor == null) "next" else null))
            }
            val vm = GatheringMixedListViewModel(SavedStateHandle(), repository)
            advanceUntilIdle()
            assertEquals(GatheringFilter.ALL, repository.calls.single().first)
            vm.more()
            vm.more()
            advanceUntilIdle()
            assertEquals(
                listOf(today, gathering, gathering.copy(id = 2)),
                vm.uiState.value.page.items,
            )
            assertEquals(2, repository.calls.size)
            assertNull(vm.uiState.value.page.nextCursor)
        }

    @Test fun changingFilterCancelsOldResponseAndRestoresSelection() =
        runTest {
            val repository = FakeGatheringListRepository()
            val saved = SavedStateHandle()
            val old = CompletableDeferred<Unit>()
            repository.fetch = { filter, _ ->
                if (filter == GatheringFilter.ALL) withContext(NonCancellable) { old.await() }
                YappResult.Success(
                    GatheringListPage(
                        if (filter == GatheringFilter.FLASH) listOf(today) else listOf(gathering),
                        null,
                    ),
                )
            }
            val vm = GatheringMixedListViewModel(saved, repository)
            runCurrent()
            vm.select(GatheringFilter.FLASH)
            runCurrent()
            old.complete(Unit)
            advanceUntilIdle()
            assertEquals(listOf(today), vm.uiState.value.page.items)
            val restored = GatheringMixedListViewModel(saved, repository)
            advanceUntilIdle()
            assertEquals(GatheringFilter.FLASH, restored.uiState.value.filter)
            assertEquals(GatheringFilter.FLASH, repository.calls.last().first)
        }

    @Test fun explicitRetryRepeatsFailedCursorAndRefreshStartsANewChain() =
        runTest {
            val repository = FakeGatheringListRepository()
            var fails = true
            repository.fetch = { _, cursor ->
                when {
                    cursor == null ->
                        YappResult.Success(
                            GatheringListPage(listOf(gathering), "next"),
                        )
                    fails -> YappResult.Failure(GatheringFailure.Unavailable)
                    else -> YappResult.Success(GatheringListPage(listOf(today), "last"))
                }
            }
            val vm = GatheringMixedListViewModel(SavedStateHandle(), repository)
            advanceUntilIdle()
            vm.more()
            advanceUntilIdle()
            vm.more()
            advanceUntilIdle()
            assertEquals(2, repository.calls.size)
            assertEquals(listOf(gathering), vm.uiState.value.page.items)
            fails = false
            vm.retry()
            advanceUntilIdle()
            assertEquals("next", repository.calls.last().second)
            assertEquals(listOf(gathering, today), vm.uiState.value.page.items)
            vm.refresh()
            advanceUntilIdle()
            assertEquals(listOf(gathering), vm.uiState.value.page.items)
            assertEquals("next", vm.uiState.value.page.nextCursor)
            assertNull(vm.uiState.value.page.failure)
        }

    @Test fun returningRefreshesAndRevokedAccessClearsPreviouslyLoadedItems() =
        runTest {
            val repository = FakeGatheringListRepository()
            repository.fetch =
                { _, _ -> YappResult.Success(GatheringListPage(listOf(today), null)) }
            val vm = GatheringMixedListViewModel(SavedStateHandle(), repository)
            vm.onVisible()
            advanceUntilIdle()
            assertEquals(1, repository.calls.size)
            repository.fetch = { _, _ -> YappResult.Failure(GatheringFailure.Forbidden) }
            vm.onVisible()
            advanceUntilIdle()
            assertEquals(2, repository.calls.size)
            assertTrue(
                vm.uiState.value.page.items
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isRefreshing)
        }
}
