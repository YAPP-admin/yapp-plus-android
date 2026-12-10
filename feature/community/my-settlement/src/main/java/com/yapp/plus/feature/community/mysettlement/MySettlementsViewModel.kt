package com.yapp.plus.feature.community.mysettlement

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.pagination.CursorPageState
import com.yapp.plus.core.ui.pagination.mergePage
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.usecase.FetchMySettlementsUseCase
import com.yapp.plus.feature.community.mysettlement.model.MySettlementsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class MySettlementsViewModel
    @Inject
    constructor(
        private val fetchMySettlements: FetchMySettlementsUseCase,
    ) : BaseViewModel<MySettlementsUiState, Nothing>(MySettlementsUiState()) {
        private var load: Job? = null

        fun refresh() {
            load?.cancel()
            updateState { it.copy(page = CursorPageState(isLoading = true)) }
            loadPage(cursor = null)
        }

        fun loadMore() {
            val page = uiState.value.page
            val cursor = page.nextCursor ?: return
            if (!page.canLoad) return
            updateState { it.copy(page = it.page.copy(isLoading = true)) }
            loadPage(cursor)
        }

        private fun loadPage(cursor: String?) {
            load =
                launchRequest(
                    onStart = { it },
                    request = { fetchMySettlements(cursor) },
                    onSuccess = { state, page ->
                        val previous = if (cursor == null) emptyList() else state.result.valueOrNull().orEmpty()
                        state.copy(
                            result = YappResult.Success(mergePage(previous, page.items) { it.afterparty.id }),
                            page = state.page.success(cursor, page.nextCursor),
                        )
                    },
                    onFailure = { state, reason ->
                        if (cursor == null) {
                            state.copy(result = YappResult.Failure(reason), page = CursorPageState())
                        } else {
                            state.copy(page = state.page.failure())
                        }
                    },
                )
        }
    }
