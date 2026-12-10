package com.yapp.plus.feature.community

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.feature.community.model.CommunityListState
import com.yapp.plus.feature.community.model.LoadingIndicator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class CommunityViewModel
    @Inject
    constructor(
        private val repository: AfterpartyRepository,
    ) : BaseViewModel<CommunityListState, Nothing>(CommunityListState()) {
        private var load: Job? = null

        init {
            refresh()
        }

        fun refresh(filter: AfterpartyFilter = uiState.value.filter) {
            reload(filter, LoadingIndicator.List)
        }

        fun pullToRefresh() {
            reload(uiState.value.filter, LoadingIndicator.PullToRefresh)
        }

        private fun reload(
            filter: AfterpartyFilter,
            indicator: LoadingIndicator,
        ) {
            load?.cancel()
            updateState { previous ->
                if (previous.filter == filter) {
                    previous.copy(loading = indicator, hasError = false, seenCursors = emptySet())
                } else {
                    CommunityListState(filter = filter, loading = indicator)
                }
            }
            request(filter, cursor = null)
        }

        fun loadMore() {
            val current = uiState.value
            val cursor = current.nextCursor ?: return
            if (current.loading != null || current.hasError) return
            updateState { it.copy(loading = LoadingIndicator.List) }
            request(current.filter, cursor)
        }

        private fun request(
            filter: AfterpartyFilter,
            cursor: String?,
        ) {
            load =
                launchRequest(
                    request = { repository.fetchAfterparties(filter, cursor) },
                    onStart = { it },
                    onSuccess = { current, page ->
                        val next = page.nextCursor
                        val repeating = next != null && next in current.seenCursors
                        val previous = if (cursor != null) current.items else emptyList()
                        current.copy(
                            items = (previous + page.items).distinctBy { it.id },
                            nextCursor = next.takeUnless { repeating },
                            seenCursors =
                                if (next == null ||
                                    repeating
                                ) {
                                    current.seenCursors
                                } else {
                                    current.seenCursors + next
                                },
                            loading = null,
                            hasError = repeating,
                        )
                    },
                    onFailure = { current, _ -> current.copy(loading = null, hasError = true) },
                )
        }
    }
