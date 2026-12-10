package com.yapp.plus.feature.community.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.main.YappIconLabel
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.feature.community.R
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun CommunityAfterpartyRow(
    item: AfterpartySummary,
    now: Instant,
    onClick: () -> Unit,
) {
    YappClickableSurface(onClick = onClick, color = YappMainColor.surface) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CommunityVoteStatus(item = item, now = now)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YappText(
                    text = item.title,
                    style = YappTypography.scaleT5Bold,
                    color = YappMainColor.textPrimary,
                )
                CommunityAfterpartyMetadata(item)
            }
        }
    }
    HorizontalDivider(color = YappMainColor.dividerMuted)
}

@Composable
internal fun CommunityAfterpartyMetadata(item: AfterpartySummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YappIconLabel(
            text = AppDateFormatter.seoulMonthDayDotDayOfWeekTime.format(item.schedule.startsAt),
            iconResource = R.drawable.ic_afterparty_calendar,
            modifier = Modifier.weight(1f),
            iconSize = 14.dp,
        )
        YappText(
            text = stringResource(DesignSystemR.string.community_responded, item.respondedCount),
            style = YappTypography.scaleT2Medium,
            color = YappMainColor.textSubtle,
        )
    }
}
