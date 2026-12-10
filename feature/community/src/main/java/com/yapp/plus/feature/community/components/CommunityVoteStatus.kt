package com.yapp.plus.feature.community.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.Instant
import java.time.temporal.ChronoUnit

@Composable
internal fun CommunityVoteStatus(
    item: AfterpartySummary,
    now: Instant,
) {
    val deadline = item.schedule.deadline
    val isOpen = item.state == AfterpartyState.OPEN && now.isBefore(deadline)
    val label =
        if (isOpen) {
            val today = now.atZone(SEOUL_ZONE).toLocalDate()
            val deadlineDate = deadline.atZone(SEOUL_ZONE).toLocalDate()
            val days = ChronoUnit.DAYS.between(today, deadlineDate)
            if (days == 0L) {
                stringResource(R.string.community_today)
            } else {
                stringResource(R.string.community_dday, days)
            }
        } else {
            stringResource(R.string.community_closed)
        }
    Box(
        modifier =
            Modifier
                .heightIn(min = 20.dp)
                .background(
                    color = if (isOpen) YappMainColor.brandWeakSurface else YappMainColor.basement,
                    shape = RoundedCornerShape(4.dp),
                ).padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        YappText(
            text = label,
            style = YappTypography.scaleT1Bold,
            color = if (isOpen) YappMainColor.brandContrast else YappMainColor.textSecondary,
        )
    }
}
