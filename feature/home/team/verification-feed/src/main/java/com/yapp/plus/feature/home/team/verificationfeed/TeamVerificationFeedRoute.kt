package com.yapp.plus.feature.home.team.verificationfeed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TeamVerificationFeedRoute(
    sessionId: Long,
    sessionTitle: String,
    onBack: () -> Unit,
) {
    val viewModel: TeamVerificationFeedViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh(sessionId) }
    TeamVerificationFeedScreen(state, sessionTitle, onBack) { viewModel.refresh(sessionId) }
}
