package com.yapp.plus.feature.community.gathering

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun GatheringListRoute(onOpen: (Long) -> Unit) {
    val viewModel: GatheringListViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GatheringListScreen(state, viewModel::select, viewModel::refresh, viewModel::more, onOpen)
}

@Composable
fun GatheringDetailRoute(
    onBack: () -> Unit,
    onPost: (Long) -> Unit,
) {
    val viewModel: GatheringDetailViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activity by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    GatheringDetailScreen(
        state,
        activity,
        { activity = it },
        onBack,
        viewModel::refresh,
        viewModel::fetchParticipants,
        viewModel::fetchActivity,
        viewModel::more,
        onPost,
    )
}

@Composable
fun GatheringPostRoute(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
) {
    val viewModel: GatheringPostViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (viewModel.uiState.value.isDeleted) onDeleted() else viewModel.refresh()
    }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted &&
            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        ) {
            onDeleted()
        }
    }
    GatheringPostScreen(
        state,
        onBack,
        viewModel::refresh,
        viewModel::fetchComments,
        viewModel::moreComments,
        viewModel::changeLike,
        viewModel::deletePost,
        viewModel::imageFailed,
        viewModel::retryImage,
    )
}
