package com.yapp.plus.feature.home.team.verifications.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.components.verification.VerificationPhoto
import com.yapp.plus.core.ui.formatter.verificationWeekLabel
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationSession

@Composable
internal fun VerificationWeekSection(
    session: TeamVerificationSession,
    onClick: (Long?) -> Unit,
    imageRevision: Int = 0,
    isRecoveringPhotos: Boolean = false,
    onPhotoUnavailable: (Long, TeamAttendancePhotoImage?) -> Unit = { _, _ -> },
    onRetry: () -> Unit = {},
) {
    Column(Modifier.fillMaxWidth().background(YappMainColor.surface).padding(bottom = 16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .noRippleClickable { onClick(null) }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            YappText(
                stringResource(R.string.home_team_verifications_week, verificationWeekLabel(session.title)),
                YappTypography.scaleT5Bold,
                YappMainColor.textPrimary,
                Modifier.weight(1f),
            )
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = YappMainColor.textSubtle,
            )
        }
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(YappMainColor.dividerMuted))
        val visiblePhotos = session.photos.filter { it.image != null }
        if (visiblePhotos.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                visiblePhotos.chunked(3).forEach { photos ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        photos.forEach { photo ->
                            Box(
                                Modifier.weight(1f).aspectRatio(1f).noRippleClickable { onClick(photo.photoId) },
                            ) {
                                key(photo.photoId, imageRevision) {
                                    VerificationPhoto(
                                        image = photo.image,
                                        isRecovering = isRecoveringPhotos,
                                        modifier = Modifier.matchParentSize(),
                                        onUnavailable = { onPhotoUnavailable(photo.photoId, photo.image) },
                                        onRetry = onRetry,
                                    )
                                }
                                Surface(
                                    modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
                                    color = Color(0xA1000000),
                                    shape = CircleShape,
                                ) {
                                    YappText(
                                        photo.teamName,
                                        YappTypography.scaleT1Medium,
                                        Color.White,
                                        Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        repeat(3 - photos.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
