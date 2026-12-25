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
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.components.verification.VerificationScreenFrame
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.feature.home.team.verifications.components.VerificationStatus
import com.yapp.plus.feature.home.team.verifications.components.VerificationWeekSection
import com.yapp.plus.feature.home.team.verifications.model.TeamVerificationListUiState

@Composable
internal fun TeamVerificationListScreen(
    state: AttendanceUiState<TeamVerificationListUiState>,
    onBack: () -> Unit,
    onSessionClick: (Long, String, Long?) -> Unit,
    onRetry: () -> Unit,
    isRefreshing: Boolean = false,
    imageRevision: Int = 0,
    isRecoveringPhotos: Boolean = false,
    onPhotoUnavailable: (Long, TeamAttendancePhotoImage?) -> Unit = { _, _ -> },
) {
    VerificationScreenFrame(
        title = stringResource(R.string.home_team_verifications_title),
        state = state,
        onBack = onBack,
        onRetry = onRetry,
        isRefreshing = isRefreshing,
        emptyMessage = stringResource(R.string.home_team_verifications_sessions_empty),
    ) { data ->
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            data.progress?.let { progress -> item { VerificationStatus(progress) } }
            if (data.sessions.isEmpty()) {
                item {
                    YappText(
                        stringResource(R.string.home_team_verifications_sessions_empty),
                        YappTypography.scaleT3Medium,
                        YappMainColor.textSubtle,
                    )
                }
            }
            items(data.sessions, key = { it.sessionId }) { session ->
                VerificationWeekSection(
                    session = session,
                    onClick = { photoId -> onSessionClick(session.sessionId, session.title, photoId) },
                    imageRevision = imageRevision,
                    isRecoveringPhotos = isRecoveringPhotos,
                    onPhotoUnavailable = onPhotoUnavailable,
                    onRetry = onRetry,
                )
            }
        }
    }
}
