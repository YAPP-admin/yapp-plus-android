package com.yapp.plus.feature.board

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.notice.model.NoticeImage
import com.yapp.plus.feature.board.model.BoardImageViewerState
import com.yapp.plus.feature.board.model.NoticeUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class BoardImageViewerTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun opensSelectedImageWithoutRefetchingValidUrl() =
        runTest {
            val image = image("second", Instant.MAX)
            val repository = FakeNoticeRepository()
            var requests = 0
            repository.fetchDetail = {
                requests++
                repository.detail(it).copy(images = listOf(image("first", Instant.MAX), image))
            }
            val viewModel = BoardViewModel(SavedStateHandle(), repository)
            viewModel.showNotice(1)
            viewModel.openImage("second")
            advanceUntilIdle()

            assertEquals(BoardImageViewerState.Content(image), viewModel.uiState.value.imageViewer)
            assertEquals(1, requests)
            viewModel.closeImage()
            assertNull(viewModel.uiState.value.imageViewer)
        }

    @Test
    fun expiredUrlIsRefreshedAndStoredInDetail() =
        runTest {
            val expired = image("image", Instant.EPOCH)
            val refreshed = image("image", Instant.MAX)
            val repository = FakeNoticeRepository()
            repository.fetchDetail = { repository.detail(it).copy(images = listOf(expired)) }
            val viewModel = BoardViewModel(SavedStateHandle(), repository)
            viewModel.showNotice(1)
            repository.fetchDetail = { repository.detail(it).copy(images = listOf(refreshed)) }
            viewModel.openImage("image")
            advanceUntilIdle()

            assertEquals(BoardImageViewerState.Content(refreshed), viewModel.uiState.value.imageViewer)
            val detail = (viewModel.uiState.value.detail as NoticeUiState.Content).value
            assertEquals(listOf(refreshed), detail.images)
        }

    @Test
    fun failedRefreshCanBeRetried() =
        runTest {
            val repository = FakeNoticeRepository()
            repository.fetchDetail = {
                repository.detail(it).copy(images = listOf(image("image", Instant.EPOCH)))
            }
            val viewModel = BoardViewModel(SavedStateHandle(), repository)
            viewModel.showNotice(1)
            repository.fetchDetail = { error("offline") }
            viewModel.openImage("image")
            advanceUntilIdle()
            assertEquals(BoardImageViewerState.Error("image"), viewModel.uiState.value.imageViewer)

            val refreshed = image("image", Instant.MAX)
            repository.fetchDetail = { repository.detail(it).copy(images = listOf(refreshed)) }
            viewModel.retryImage()
            advanceUntilIdle()
            assertEquals(BoardImageViewerState.Content(refreshed), viewModel.uiState.value.imageViewer)
        }

    @Test
    fun closingDuringRefreshDoesNotReopenViewer() =
        runTest {
            val repository = FakeNoticeRepository()
            repository.fetchDetail = {
                repository.detail(it).copy(images = listOf(image("image", Instant.EPOCH)))
            }
            val viewModel = BoardViewModel(SavedStateHandle(), repository)
            viewModel.showNotice(1)
            val response = CompletableDeferred<Unit>()
            repository.fetchDetail = {
                withContext(NonCancellable) { response.await() }
                repository.detail(it).copy(images = listOf(image("image", Instant.MAX)))
            }
            viewModel.openImage("image")
            assertEquals(BoardImageViewerState.Loading("image"), viewModel.uiState.value.imageViewer)
            viewModel.closeImage()
            response.complete(Unit)
            advanceUntilIdle()
            assertNull(viewModel.uiState.value.imageViewer)
        }

    private fun image(
        key: String,
        expiresAt: Instant,
    ): NoticeImage = NoticeImage(key, "첨부 이미지", "https://example.com/$key", expiresAt)
}
