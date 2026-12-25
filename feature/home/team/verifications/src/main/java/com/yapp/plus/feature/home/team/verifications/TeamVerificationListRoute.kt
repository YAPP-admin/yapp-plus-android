package com.yapp.plus.feature.home.team.verifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TeamVerificationListRoute(
    onBack: () -> Unit,
    onSessionClick: (Long, String, Long?) -> Unit,
) {
    val viewModel: TeamVerificationListViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val refreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val imageRevision by viewModel.imageRevision.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshExpiredPhotos() }
    TeamVerificationListScreen(
        state = state,
        onBack = onBack,
        onSessionClick = onSessionClick,
        onRetry = viewModel::refresh,
        isRefreshing = refreshing,
        imageRevision = imageRevision,
        onPhotoUnavailable = viewModel::onPhotoUnavailable,
    )
}
