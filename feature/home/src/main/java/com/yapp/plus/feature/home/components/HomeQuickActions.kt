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
import com.yapp.plus.core.designsystem.theme.YappHomeTypography
import com.yapp.plus.feature.home.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

private val quickActionHeight = 70.dp
private val teamPhotoTipOffset = (-15).dp

@Composable
internal fun HomeQuickActions(
    onSessionsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onReportClick: () -> Unit = {},
    showReportTip: Boolean = false,
    showTeamPhotoUploadTip: Boolean = false,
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
            Box(Modifier.weight(1f)) {
                HomeQuickAction(
                    title = stringResource(DesignSystemR.string.home_report),
                    description = stringResource(DesignSystemR.string.home_report_before),
                    image = R.drawable.graphic_report,
                    onClick = onReportClick,
                    modifier = Modifier.fillMaxWidth(),
                    imageModifier = Modifier.size(width = 102.dp, height = quickActionHeight),
                )
                if (showReportTip) {
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.TopCenter) {
                        HomeTooltip(
                            text = stringResource(DesignSystemR.string.home_report_tip),
                            modifier = Modifier.offset(y = quickActionHeight + 9.dp),
                        )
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
    imageModifier: Modifier = Modifier.size(width = 101.5.dp, height = 70.dp),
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
                YappText(title, YappHomeTypography.cardTitle, YappHomeColor.text)
                YappText(description, YappHomeTypography.label, YappHomeColor.subtle)
            }
        }
    }
}
