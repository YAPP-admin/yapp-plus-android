package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListItem
import com.yapp.plus.domain.gathering.model.ImpromptuCard
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun GatheringListItemCard(
    item: GatheringListItem,
    filter: GatheringFilter,
    onClick: () -> Unit,
) {
    val thumbnail =
        when (item) {
            is GatheringCard -> item.thumbnailUrl
            is ImpromptuCard -> item.thumbnailUrl
        }
    Row(
        Modifier
            .fillMaxWidth()
            .noRippleClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GatheringImage(
            thumbnail,
            null,
            Modifier.size(72.dp).border(1.dp, YappMainColor.divider, RoundedCornerShape(12.dp)),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            GatheringListItemBadge(item, filter)
            when (item) {
                is GatheringCard ->
                    GatheringListItemBody(
                        title = item.title,
                        description = item.subtitle,
                        date = gatheringDate(item.recruitmentClosesAt),
                        participantCount = item.participantCount,
                        capacity = item.capacity,
                    )
                is ImpromptuCard ->
                    GatheringListItemBody(
                        title = item.title,
                        description = item.body,
                        date =
                            item.startsTime?.let {
                                AppDateFormatter.seoulMonthDayDotDayOfWeekTime.format(
                                    item.startsDate.atTime(it),
                                )
                            } ?: stringResource(DesignSystemR.string.gathering_time_undecided),
                        participantCount = item.participantCount,
                        capacity = item.capacity,
                    )
            }
        }
    }
}

@Composable
internal fun GatheringListItemBody(
    title: String,
    description: String,
    date: String,
    participantCount: Int,
    capacity: Int?,
) {
    YappText(
        title,
        YappTypography.scaleT5Bold,
        YappMainColor.textPrimary,
        Modifier.fillMaxWidth(),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    YappText(
        description,
        YappTypography.scaleT3Medium,
        YappMainColor.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        YappText(
            date,
            YappTypography.scaleT2Medium,
            YappMainColor.textSubtle,
            Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        GatheringMemberCount(participantCount = participantCount, capacity = capacity)
    }
}
