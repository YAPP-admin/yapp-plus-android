package com.yapp.plus.feature.community.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class AfterpartyBannerViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    @Test
    fun refreshSelectsFirstPartyBeforeItsDeadlineAndHidesBannerOnFailure() {
        val parties = FakeAfterpartyBannerRepository()
        val viewModel = AfterpartyBannerViewModel(parties)
        val expired = summary(1, Instant.EPOCH)
        val firstOpen = summary(2, Instant.MAX)
        val nextOpen = summary(3, Instant.MAX)
        val page = AfterpartyPage(listOf(expired, firstOpen, nextOpen), nextCursor = null)
        parties.response.complete(YappResult.Success(page))

        viewModel.refresh()

        assertEquals(firstOpen, viewModel.uiState.value.party)
        assertEquals(listOf(AfterpartyFilter.OPEN), parties.filters)

        parties.response = CompletableDeferred()
        viewModel.refresh()
        assertEquals(firstOpen, viewModel.uiState.value.party)

        parties.response.complete(YappResult.Failure(AfterpartyFailure.Unavailable))
        assertNull(viewModel.uiState.value.party)
    }

    @Test
    fun refreshSkipsDuplicateRequestWhileInFlight() {
        val parties = FakeAfterpartyBannerRepository()
        val viewModel = AfterpartyBannerViewModel(parties)

        viewModel.refresh()
        viewModel.refresh()
        assertEquals(listOf(AfterpartyFilter.OPEN), parties.filters)

        parties.response.complete(YappResult.Success(AfterpartyPage(emptyList(), null)))
        assertNull(viewModel.uiState.value.party)
        viewModel.refresh()
        assertEquals(listOf(AfterpartyFilter.OPEN, AfterpartyFilter.OPEN), parties.filters)
    }

    private fun summary(
        id: Long,
        deadline: Instant,
    ): AfterpartySummary {
        val detail = FakeAfterparties().detail
        return AfterpartySummary(
            id = id,
            title = detail.title,
            schedule = detail.schedule.copy(deadline = deadline),
            state = detail.state,
            respondedCount = 0,
        )
    }
}
