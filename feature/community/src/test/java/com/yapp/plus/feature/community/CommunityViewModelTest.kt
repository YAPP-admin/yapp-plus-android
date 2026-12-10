package com.yapp.plus.feature.community

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartySchedule
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.feature.community.model.LoadingIndicator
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CommunityViewModelTest {
    @Test
    fun appendsOnlyNewItemsAndStopsOnARepeatingCursor() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val repository =
                    FakeRepository { _, cursor ->
                        val items = if (cursor == null) listOf(party(1)) else listOf(party(1), party(2))
                        YappResult.Success(AfterpartyPage(items, "next"))
                    }
                val viewModel = CommunityViewModel(repository)
                advanceUntilIdle()

                viewModel.loadMore()
                viewModel.loadMore()
                advanceUntilIdle()

                val state = viewModel.uiState.value
                assertEquals(listOf(1L, 2L), state.items.map { it.id })
                assertNull(state.nextCursor)
                assertNull(state.loading)
                assertTrue(state.hasError)
                assertEquals(listOf(null, "next"), repository.cursors)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun keepsTheCurrentListDuringRefreshButClearsItWhenTheFilterChanges() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val repository =
                    FakeRepository { filter, _ ->
                        val item = if (filter == AfterpartyFilter.CLOSED) party(2) else party(1)
                        YappResult.Success(AfterpartyPage(listOf(item), null))
                    }
                val viewModel = CommunityViewModel(repository)
                advanceUntilIdle()

                viewModel.pullToRefresh()
                assertEquals(listOf(party(1)), viewModel.uiState.value.items)
                assertEquals(LoadingIndicator.PullToRefresh, viewModel.uiState.value.loading)
                advanceUntilIdle()

                viewModel.refresh(AfterpartyFilter.CLOSED)
                assertTrue(
                    viewModel.uiState.value.items
                        .isEmpty(),
                )
                assertEquals(LoadingIndicator.List, viewModel.uiState.value.loading)
                advanceUntilIdle()

                assertEquals(listOf(party(2)), viewModel.uiState.value.items)
                assertEquals(AfterpartyFilter.CLOSED, viewModel.uiState.value.filter)
                assertFalse(viewModel.uiState.value.hasError)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun ignoresALatePageFromThePreviousFilter() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val oldPage = CompletableDeferred<AfterpartyPage<AfterpartySummary>>()
            try {
                val repository =
                    FakeRepository { filter, cursor ->
                        val page =
                            when {
                                filter == AfterpartyFilter.CLOSED -> AfterpartyPage(listOf(party(3)), "next")
                                cursor == null -> AfterpartyPage(listOf(party(1)), "next")
                                else -> withContext(NonCancellable) { oldPage.await() }
                            }
                        YappResult.Success(page)
                    }
                val viewModel = CommunityViewModel(repository)
                advanceUntilIdle()

                viewModel.loadMore()
                runCurrent()
                viewModel.refresh(AfterpartyFilter.CLOSED)
                runCurrent()
                oldPage.complete(AfterpartyPage(listOf(party(2)), "next"))
                advanceUntilIdle()

                val state = viewModel.uiState.value
                assertEquals(AfterpartyFilter.CLOSED, state.filter)
                assertEquals(listOf(party(3)), state.items)
                assertEquals("next", state.nextCursor)
                assertEquals(setOf("next"), state.seenCursors)
                assertFalse(state.hasError)
                assertEquals(listOf(null, "next", null), repository.cursors)
            } finally {
                oldPage.cancel()
                Dispatchers.resetMain()
            }
        }

    private fun party(id: Long) =
        AfterpartySummary(id, "뒤풀이", AfterpartySchedule(Instant.EPOCH, "", Instant.EPOCH, ""), AfterpartyState.OPEN, 0)

    private class FakeRepository(
        private val fetch: suspend (
            AfterpartyFilter,
            String?,
        ) -> YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure>,
    ) : AfterpartyRepository {
        val cursors = mutableListOf<String?>()

        override suspend fun fetchAfterparties(
            filter: AfterpartyFilter,
            cursor: String?,
        ): YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure> {
            cursors.add(cursor)
            return fetch(filter, cursor)
        }

        override suspend fun fetchAllAfterparties(filter: AfterpartyFilter): Nothing = error("Unexpected request")

        override suspend fun fetchAfterparty(id: Long): Nothing = error("Unexpected request")

        override suspend fun fetchAllAttendees(id: Long): Nothing = error("Unexpected request")

        override suspend fun updateResponse(
            id: Long,
            response: AfterpartyResponse,
        ): Nothing = error("Unexpected request")
    }
}
