package com.yapp.plus.feature.home.team.verifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.ui.components.verification.VerificationScreenFrame
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.feature.home.team.verifications.components.VerificationStatus
import com.yapp.plus.feature.home.team.verifications.components.VerificationWeekSection
import com.yapp.plus.feature.home.team.verifications.model.TeamVerificationListUiState

@Composable
internal fun TeamVerificationListScreen(
    state: AttendanceUiState<TeamVerificationListUiState>,
    onBack: () -> Unit,
    onSessionClick: (Long, String) -> Unit,
    onRetry: () -> Unit,
) {
    VerificationScreenFrame(stringResource(R.string.home_team_verifications_title), state, onBack, onRetry) { data ->
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            data.progress?.let { progress -> item { VerificationStatus(progress) } }
            items(data.sessions, key = { it.sessionId }) { session ->
                VerificationWeekSection(session) { onSessionClick(session.sessionId, session.title) }
            }
        }
    }
}
