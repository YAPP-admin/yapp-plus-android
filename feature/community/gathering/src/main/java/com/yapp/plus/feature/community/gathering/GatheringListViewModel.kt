package com.yapp.plus.feature.community.gathering

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.repository.GatheringRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class GatheringListViewModel
    @Inject
    constructor(
        private val savedState: SavedStateHandle,
        private val repository: GatheringRepository,
    ) : BaseViewModel<GatheringListState, Nothing>(
            GatheringListState(
                filter =
                    GatheringFilter.entries.find { it.name == savedState.get<String>("gatheringFilter") }
                        ?: GatheringFilter.GATHERING,
            ),
        ) {
        private var job: Job? = null

        init {
            refresh()
        }

        fun select(filter: GatheringFilter) {
            if (filter == uiState.value.filter) return
            job?.cancel()
            savedState["gatheringFilter"] = filter.name
            updateState { GatheringListState(filter = filter) }
            refresh()
        }

        fun refresh() {
            job?.cancel()
            request(null)
        }

        fun more() {
            val state = uiState.value
            if (job?.isActive == true || state.page.isLoading) return
            request(state.page.nextCursor ?: return)
        }

        private fun request(cursor: String?) {
            val filter = uiState.value.filter
            job =
                launchRequest(
                    request = { repository.fetchGatherings(filter, cursor) },
                    onStart = { it.copy(page = it.page.copy(isLoading = true, failure = null)) },
                    onSuccess = {
                        state,
                        page,
                        ->
                        state.copy(
                            page =
                                state.page.loaded(
                                    page.items,
                                    cursor,
                                    page.nextCursor,
                                ) { it.id },
                        )
                    },
                    onFailure = { state, reason -> state.copy(page = state.page.failed(reason)) },
                )
        }
    }
