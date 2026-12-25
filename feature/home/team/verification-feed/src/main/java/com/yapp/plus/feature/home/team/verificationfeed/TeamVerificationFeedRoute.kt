package com.yapp.plus.feature.home.team.verificationfeed

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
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
    val isRecoveringPhotos by viewModel.isRecoveringPhotos.collectAsStateWithLifecycle()
    LaunchedEffect(sessionId) { viewModel.load(sessionId) }
    val activityOwner = LocalActivity.current as? LifecycleOwner
    var wasBackgrounded by remember { mutableStateOf(false) }
    if (activityOwner != null) {
        LifecycleEventEffect(Lifecycle.Event.ON_STOP, lifecycleOwner = activityOwner) {
            wasBackgrounded = true
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshExpiredPhotos(retryOnResume = wasBackgrounded)
        wasBackgrounded = false
    }
    TeamVerificationFeedScreen(
        state = state,
        sessionTitle = sessionTitle,
        onBack = onBack,
        onRetry = { viewModel.refresh(sessionId) },
        photoId = photoId,
        isRefreshing = refreshing,
        imageRevision = imageRevision,
        isRecoveringPhotos = isRecoveringPhotos || refreshing,
        onPhotoUnavailable = viewModel::onPhotoUnavailable,
    )
}
