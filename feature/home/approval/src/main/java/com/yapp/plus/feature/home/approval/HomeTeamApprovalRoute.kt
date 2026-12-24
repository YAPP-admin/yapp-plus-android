package com.yapp.plus.feature.home.approval

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKey

@Composable
fun HomeTeamApprovalRoute(
    sessionId: Long?,
    content: @Composable (
        shownResults: Map<Long, TeamAttendanceResultKey>?,
        onShown: (TeamAttendanceResultKey) -> Unit,
    ) -> Unit,
) {
    val viewModel: HomeTeamApprovalViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(sessionId) {
        if (sessionId != null) viewModel.loadAccount()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (sessionId != null) viewModel.loadAccount()
    }
    content(state.shownResults, viewModel::markShown)
}
