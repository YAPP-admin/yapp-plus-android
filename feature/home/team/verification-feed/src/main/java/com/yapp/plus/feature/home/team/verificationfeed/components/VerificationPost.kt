package com.yapp.plus.feature.home.team.verificationfeed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.components.verification.VerificationAvatar
import com.yapp.plus.core.ui.components.verification.VerificationPhoto
import com.yapp.plus.domain.attendance.model.TeamVerificationPost

@Composable
internal fun VerificationPost(
    post: TeamVerificationPost,
    onOpen: () -> Unit = {},
    imageRevision: Int = 0,
    isRecoveringPhotos: Boolean = false,
    onUnavailable: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(YappMainColor.surface)
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            VerificationAvatar(post.uploaderPosition, 36.dp, false)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                YappText(post.teamName, YappTypography.scaleT4Bold, YappMainColor.textPrimary)
                YappText(
                    stringResource(
                        R.string.home_team_verifications_author,
                        post.uploaderName ?: stringResource(R.string.home_team_verifications_unknown_author),
                        post.uploadedTime,
                    ),
                    YappTypography.scaleT3Regular,
                    YappMainColor.textSubtle,
                )
            }
        }
        key(post.photoId, imageRevision) {
            VerificationPhoto(
                image = post.image,
                isRecovering = isRecoveringPhotos,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .noRippleClickable(onClick = onOpen),
                onUnavailable = onUnavailable,
                onRetry = onRetry,
            )
        }
        YappText(
            stringResource(R.string.home_team_verifications_attended, post.attendedCount, post.teamMemberCount),
            YappTypography.scaleT3Medium,
            YappMainColor.textSecondary,
            Modifier.align(Alignment.End),
        )
    }
}
