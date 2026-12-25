package com.yapp.plus.feature.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.home.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

private val quickActionHeight = 70.dp
private val sessionsImageWidth = 101.5.dp
private val reportImageWidth = 102.dp
private val reportTipSpacing = 9.dp
private val teamPhotoTipOffset = (-26).dp

@Composable
internal fun HomeQuickActions(
    onSessionsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onReportClick: () -> Unit = {},
    showReportTip: Boolean = false,
    showTeamPhotoUploadTip: Boolean = false,
    showReportAction: Boolean = true,
) {
    Box(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeQuickAction(
                title = stringResource(DesignSystemR.string.home_all_sessions),
                description = stringResource(DesignSystemR.string.home_check),
                image = R.drawable.home_action_sessions,
                onClick = onSessionsClick,
                modifier = Modifier.weight(1f),
            )
            if (showReportAction) {
                Box(Modifier.weight(1f)) {
                    HomeQuickAction(
                        title = stringResource(DesignSystemR.string.home_report),
                        description = stringResource(DesignSystemR.string.home_report_before),
                        image = R.drawable.graphic_report,
                        onClick = onReportClick,
                        modifier = Modifier.fillMaxWidth(),
                        imageModifier = Modifier.size(width = reportImageWidth, height = quickActionHeight),
                    )
                    if (showReportTip) {
                        Box(Modifier.matchParentSize(), contentAlignment = Alignment.TopCenter) {
                            HomeTooltip(
                                text = stringResource(DesignSystemR.string.home_report_tip),
                                modifier = Modifier.offset(y = quickActionHeight + reportTipSpacing),
                            )
                        }
                    }
                }
            }
        }
        if (showTeamPhotoUploadTip) {
            HomeTooltip(
                text = stringResource(DesignSystemR.string.home_team_photo_upload_tip),
                modifier = Modifier.align(Alignment.TopCenter).offset(y = teamPhotoTipOffset),
            )
        }
    }
}

@Composable
internal fun HomeQuickAction(
    title: String,
    description: String,
    image: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier.size(width = sessionsImageWidth, height = quickActionHeight),
    enabled: Boolean = true,
) {
    YappClickableSurface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = YappHomeColor.surface,
    ) {
        Box(Modifier.height(quickActionHeight)) {
            Image(
                painterResource(image),
                null,
                Modifier.align(Alignment.TopEnd).then(imageModifier),
                contentScale = ContentScale.Inside,
            )
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                YappText(title, YappTypography.scaleT5Bold, YappHomeColor.text)
                YappText(description, YappTypography.scaleT3Medium, YappHomeColor.subtle)
            }
        }
    }
}
