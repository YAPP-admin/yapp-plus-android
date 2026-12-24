package com.yapp.plus.feature.home.team.verifications.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.components.verification.VerificationAvatar
import com.yapp.plus.core.ui.formatter.verificationWeekLabel
import com.yapp.plus.domain.attendance.model.TeamVerificationProgress

@Composable
internal fun VerificationStatus(progress: TeamVerificationProgress) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(YappMainColor.surface)
                .padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                YappText(
                    stringResource(
                        R.string.home_team_verifications_progress,
                        verificationWeekLabel(progress.sessionName),
                    ),
                    YappTypography.scaleT5Bold,
                    YappMainColor.textPrimary,
                    Modifier.weight(1f),
                )
                Row {
                    YappText(
                        progress.approvedTeamCount.toString(),
                        YappTypography.scaleT4Medium,
                        YappMainColor.textPrimary,
                    )
                    YappText(
                        " / " + stringResource(R.string.home_team_verifications_completed, progress.totalTeamCount),
                        YappTypography.scaleT4Medium,
                        YappMainColor.textSubtle,
                    )
                }
            }
            val ratio =
                if (progress.totalTeamCount == 0) {
                    0f
                } else {
                    (progress.approvedTeamCount.toFloat() / progress.totalTeamCount).coerceIn(0f, 1f)
                }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(YappMainColor.basement),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(ratio)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(YappMainColor.brand),
                )
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                progress.teams.forEach { team ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        VerificationAvatar(team.uploaderPosition, 40.dp, !team.approved, team.approved)
                        YappText(
                            team.teamName,
                            YappTypography.scaleT2Regular,
                            if (team.approved) YappMainColor.textSecondary else YappMainColor.textSubtle,
                        )
                    }
                }
            }
        }
    }
}
