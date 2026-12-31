package com.yapp.plus.feature.community.gathering

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListItem
import com.yapp.plus.domain.gathering.model.GatheringType
import com.yapp.plus.domain.gathering.model.ImpromptuCard
import com.yapp.plus.feature.community.gathering.components.GatheringBadge
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun GatheringListItemBadge(
    item: GatheringListItem,
    filter: GatheringFilter,
) {
    when {
        filter == GatheringFilter.ALL && item.type == GatheringType.GATHERING ->
            GatheringBadge(
                stringResource(DesignSystemR.string.gathering_filter),
                YappMainColor.informativeWeak,
                YappMainColor.session,
            )
        filter == GatheringFilter.ALL ->
            GatheringBadge(
                stringResource(DesignSystemR.string.gathering_flash),
                YappMainColor.warningWeak,
                YappMainColor.warning,
            )
        item is ImpromptuCard ->
            GatheringBadge(
                stringResource(
                    if (item.isRecruiting) {
                        DesignSystemR.string.gathering_recruiting
                    } else {
                        DesignSystemR.string.gathering_recruitment_closed
                    },
                ),
                if (item.isRecruiting) YappMainColor.assignmentWeak else YappMainColor.basement,
                if (item.isRecruiting) YappMainColor.assignment else YappMainColor.textSecondary,
            )
    }
}
