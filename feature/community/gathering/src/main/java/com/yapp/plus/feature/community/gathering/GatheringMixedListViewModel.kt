package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.repository.GatheringListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class GatheringMixedListViewModel
    @Inject
    constructor(
        private val savedState: SavedStateHandle,
        private val repository: GatheringListRepository,
    ) : BaseViewModel<GatheringMixedListState, Nothing>(
            GatheringMixedListState(
                filter =
                    GatheringFilter.entries.find {
                        it.name == savedState.get<String>(FILTER_KEY)
                    } ?: GatheringFilter.ALL,
            ),
        ) {
        private var job: Job? = null
        private var failedCursor: String? = null
        private var hasResumed = false

        init {
            refresh()
        }

        fun onVisible() {
            if (hasResumed) refresh() else hasResumed = true
        }

        fun select(filter: GatheringFilter) {
            if (filter == uiState.value.filter) return
            job?.cancel()
            savedState[FILTER_KEY] = filter.name
            updateState { GatheringMixedListState(filter = filter) }
            refresh()
        }

        fun refresh() {
            job?.cancel()
            request(null)
        }

        fun retry() {
            if (job?.isActive == true || uiState.value.page.failure == null) return
            request(failedCursor)
        }

        fun more() {
            val page = uiState.value.page
            if (job?.isActive == true || page.isLoading || page.failure != null) return
            request(page.nextCursor ?: return)
        }

        private fun request(cursor: String?) {
            val filter = uiState.value.filter
            failedCursor = cursor
            job =
                launchRequest(
                    request = { repository.fetchList(filter, cursor) },
                    onStart = {
                        it.copy(
                            isRefreshing = cursor == null && it.page.isLoaded,
                            page = it.page.copy(isLoading = true, failure = null),
                        )
                    },
                    onSuccess = { state, page ->
                        state.copy(
                            page =
                                state.page.loaded(
                                    items = page.items,
                                    cursor = cursor,
                                    next = page.nextCursor,
                                ) { it.key },
                            isRefreshing = false,
                        )
                    },
                    onFailure = { state, reason ->
                        state.copy(page = state.page.failed(reason), isRefreshing = false)
                    },
                )
        }

        private companion object {
            const val FILTER_KEY = "gatheringMixedFilter"
        }
    }
