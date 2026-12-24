package com.yapp.plus.feature.home.team.verificationfeed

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
import com.yapp.plus.core.ui.formatter.verificationWeekLabel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.feature.home.team.verificationfeed.components.VerificationPost

@Composable
internal fun TeamVerificationFeedScreen(
    state: AttendanceUiState<TeamVerificationFeed>,
    sessionTitle: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    VerificationScreenFrame(
        stringResource(R.string.home_team_verifications_feed, verificationWeekLabel(sessionTitle)),
        state,
        onBack,
        onRetry,
    ) { data ->
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(data.items, key = { it.photoId }) { post -> VerificationPost(post) }
        }
    }
}
