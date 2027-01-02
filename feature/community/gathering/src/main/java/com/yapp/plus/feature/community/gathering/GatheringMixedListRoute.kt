package com.yapp.plus.feature.community.gathering

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.domain.gathering.model.GatheringListKey

@Composable
fun GatheringMixedListRoute(
    onOpen: (GatheringListKey) -> Unit,
    onCreate: () -> Unit,
) {
    val viewModel: GatheringMixedListViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onVisible() }
    GatheringMixedListScreen(
        filter = state.filter,
        page = state.page,
        onFilter = viewModel::select,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onMore = viewModel::more,
        onOpen = onOpen,
        onCreate = onCreate,
        isRefreshing = state.isRefreshing,
    )
}
