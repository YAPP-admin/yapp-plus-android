package com.yapp.plus.feature.home.team.verificationfeed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TeamVerificationFeedRoute(
    sessionId: Long,
    sessionTitle: String,
    photoId: Long? = null,
    onBack: () -> Unit,
) {
    val viewModel: TeamVerificationFeedViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val refreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val imageRevision by viewModel.imageRevision.collectAsStateWithLifecycle()
    LaunchedEffect(sessionId) { viewModel.load(sessionId) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshExpiredPhotos() }
    TeamVerificationFeedScreen(
        state = state,
        sessionTitle = sessionTitle,
        onBack = onBack,
        onRetry = { viewModel.refresh(sessionId) },
        photoId = photoId,
        isRefreshing = refreshing,
        imageRevision = imageRevision,
        onPhotoUnavailable = viewModel::onPhotoUnavailable,
    )
}
