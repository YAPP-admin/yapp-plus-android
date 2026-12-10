package com.yapp.plus.feature.home.approval

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeTeamApprovalRoute(
    sessionId: Long?,
    content: @Composable (isAcknowledged: Boolean, onAcknowledge: () -> Unit) -> Unit,
) {
    val viewModel: HomeTeamApprovalViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isAcknowledged = sessionId != null && sessionId in state.acknowledgedSessions
    content(isAcknowledged) {
        sessionId?.let(viewModel::acknowledge)
    }
}
