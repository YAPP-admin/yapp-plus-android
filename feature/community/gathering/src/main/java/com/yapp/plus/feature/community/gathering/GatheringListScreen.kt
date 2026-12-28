package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.chip.YappFilterChip
import com.yapp.plus.core.designsystem.components.refresh.YappPullToRefreshBox
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun GatheringListScreen(
    state: GatheringListState,
    onFilter: (GatheringFilter) -> Unit,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    onOpen: (Long) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val labels =
                listOf(
                    DesignSystemR.string.gathering_all,
                    DesignSystemR.string.gathering_filter,
                    DesignSystemR.string.gathering_flash,
                )
            GatheringFilter.entries.forEachIndexed { index, filter ->
                YappFilterChip(
                    stringResource(labels[index]),
                    state.filter == filter,
                    { onFilter(filter) },
                )
            }
        }
        YappPullToRefreshBox(
            isRefreshing = state.page.isLoading && state.page.isLoaded,
            onRefresh = onRefresh,
        ) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp)) {
                items(
                    state.page.items,
                    key = { it.id },
                ) { card -> GatheringCardRow(card) { onOpen(card.id) } }
                if (state.page.isLoaded && state.page.items.isEmpty() && state.page.failure == null) {
                    item {
                        YappText(
                            stringResource(DesignSystemR.string.gathering_empty),
                            YappTypography.scaleT4Regular,
                            YappMainColor.textSubtle,
                            Modifier.padding(20.dp),
                        )
                    }
                }
                item {
                    GatheringFeedback(
                        state.page.failure,
                        state.page.isLoading && !state.page.isLoaded,
                        onRefresh,
                    )
                }
                if (state.page.nextCursor != null) {
                    item {
                        LaunchedEffect(state.page.items.size) { onMore() }
                        YappButton(
                            stringResource(DesignSystemR.string.gathering_more),
                            onMore,
                            enabled = !state.page.isLoading,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GatheringCardRow(
    card: GatheringCard,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().noRippleClickable(onClick = onClick).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GatheringImage(card.thumbnailUrl, null, Modifier.size(72.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YappText(
                card.title,
                YappTypography.scaleT5Bold,
                YappMainColor.textPrimary,
                maxLines = 2,
            )
            YappText(
                card.subtitle,
                YappTypography.scaleT3Medium,
                YappMainColor.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                YappText(
                    gatheringDate(card.recruitmentClosesAt),
                    YappTypography.scaleT2Medium,
                    YappMainColor.textSubtle,
                )
                GatheringMemberCount(
                    participantCount = card.participantCount,
                    capacity = card.capacity,
                )
            }
        }
    }
    HorizontalDivider(color = YappMainColor.divider)
}

@Composable
internal fun GatheringMemberCount(
    participantCount: Int,
    capacity: Int?,
) {
    val members =
        if (capacity == null) {
            stringResource(DesignSystemR.string.gathering_participant_count, participantCount)
        } else {
            stringResource(DesignSystemR.string.gathering_members_count, participantCount, capacity)
        }
    YappText(members, YappTypography.scaleT2Medium, YappMainColor.textSubtle)
}
