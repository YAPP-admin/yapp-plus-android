package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.chip.YappFilterChip
import com.yapp.plus.core.designsystem.components.refresh.YappPullToRefreshBox
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListItem
import com.yapp.plus.domain.gathering.model.GatheringListKey
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun GatheringMixedListScreen(
    filter: GatheringFilter,
    page: GatheringPageState<GatheringListItem>,
    onFilter: (GatheringFilter) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onMore: () -> Unit,
    onOpen: (GatheringListKey) -> Unit,
    onCreate: () -> Unit,
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(YappMainColor.surface)) {
        Column(Modifier.fillMaxSize()) {
            GatheringMixedListFilters(filter, onFilter)
            YappPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
            ) {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (filter == GatheringFilter.FLASH) 80.dp else 16.dp,
                        ),
                ) {
                    items(page.items, key = { "${it.type}:${it.id}" }) { item ->
                        GatheringListItemCard(item, filter) { onOpen(item.key) }
                        HorizontalDivider(color = YappMainColor.dividerMuted)
                    }
                    item {
                        GatheringMixedListFeedback(page, isRefreshing, onRetry)
                    }
                    if (page.nextCursor != null) {
                        item {
                            LaunchedEffect(page.nextCursor) {
                                if (!page.isLoading && page.failure == null) onMore()
                            }
                            YappButton(
                                stringResource(DesignSystemR.string.gathering_more),
                                onMore,
                                enabled = !page.isLoading,
                            )
                        }
                    }
                }
            }
        }
        if (filter == GatheringFilter.FLASH) {
            GatheringCreateButton(onCreate, Modifier.align(Alignment.BottomEnd).padding(16.dp))
        }
    }
}

@Composable
internal fun GatheringMixedListFilters(
    selected: GatheringFilter,
    onFilter: (GatheringFilter) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (filter in GatheringFilter.entries) {
            val label =
                when (filter) {
                    GatheringFilter.ALL -> DesignSystemR.string.gathering_all
                    GatheringFilter.GATHERING -> DesignSystemR.string.gathering_filter
                    GatheringFilter.FLASH -> DesignSystemR.string.gathering_flash
                }
            YappFilterChip(stringResource(label), selected == filter, { onFilter(filter) })
        }
    }
}

@Composable
internal fun GatheringMixedListFeedback(
    page: GatheringPageState<GatheringListItem>,
    isRefreshing: Boolean = false,
    onRetry: () -> Unit,
) {
    if (page.isLoaded && !page.isLoading && page.items.isEmpty() && page.failure == null) {
        YappText(
            stringResource(DesignSystemR.string.gathering_empty),
            YappTypography.scaleT4Regular,
            YappMainColor.textSubtle,
            Modifier.padding(20.dp),
        )
    }
    GatheringFeedback(page.failure, page.isLoading && !isRefreshing, onRetry)
}
