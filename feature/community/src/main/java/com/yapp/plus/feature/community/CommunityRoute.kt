package com.yapp.plus.feature.community

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.components.main.YappMainHeader
import com.yapp.plus.core.designsystem.components.refresh.YappPullToRefreshBox
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.feature.community.components.CommunityAfterpartyRow
import com.yapp.plus.feature.community.components.CommunityEmptyState
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.feature.community.components.CommunityGatherings
import com.yapp.plus.feature.community.components.CommunityLoading
import com.yapp.plus.feature.community.components.CommunityTabs
import com.yapp.plus.feature.community.components.CommunityVoteFilters
import com.yapp.plus.feature.community.model.CommunityListState
import com.yapp.plus.feature.community.model.CommunityTab
import com.yapp.plus.feature.community.model.LoadingIndicator
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun CommunityRoute(
    gatheringsContent: (@Composable () -> Unit)? = null,
    onAfterpartyClick: (Long) -> Unit,
) {
    val viewModel: CommunityViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CommunityList(
        state = state,
        onFilter = viewModel::refresh,
        onRefresh = viewModel::pullToRefresh,
        onMore = viewModel::loadMore,
        onAfterpartyClick = onAfterpartyClick,
        gatheringsContent = gatheringsContent,
    )
}

@Composable
internal fun CommunityList(
    state: CommunityListState,
    onFilter: (AfterpartyFilter) -> Unit,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    onAfterpartyClick: (Long) -> Unit,
    now: Instant = Instant.now(),
    gatheringsContent: (@Composable () -> Unit)? = null,
) {
    var section by rememberSaveable { mutableStateOf(CommunityTab.Afterparties) }
    val sectionState = rememberSaveableStateHolder()

    Column(
        Modifier
            .fillMaxSize()
            .background(YappMainColor.surface),
    ) {
        YappMainHeader(title = stringResource(DesignSystemR.string.community_title))
        CommunityTabs(selectedSection = section, onSelect = { section = it })
        sectionState.SaveableStateProvider(section.name) {
            when (section) {
                CommunityTab.Afterparties ->
                    CommunityAfterpartyList(
                        state = state,
                        onFilter = onFilter,
                        onRefresh = onRefresh,
                        onMore = onMore,
                        onAfterpartyClick = onAfterpartyClick,
                        now = now,
                    )
                CommunityTab.Gatherings ->
                    if (gatheringsContent != null) gatheringsContent() else CommunityGatherings()
            }
        }
    }
}

@Composable
private fun CommunityAfterpartyList(
    state: CommunityListState,
    onFilter: (AfterpartyFilter) -> Unit,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    onAfterpartyClick: (Long) -> Unit,
    now: Instant,
) {
    val isRefreshing = state.loading == LoadingIndicator.PullToRefresh
    val isListLoading = state.loading == LoadingIndicator.List

    CommunityVoteFilters(selectedFilter = state.filter, onFilter = onFilter)
    YappPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        showIndicator = !isListLoading,
    ) {
        if (isListLoading && state.items.isEmpty()) {
            CommunityLoading()
        } else if (state.loading == null && !state.hasError && state.items.isEmpty()) {
            val emptyMessage =
                when (state.filter) {
                    AfterpartyFilter.ALL, AfterpartyFilter.OPEN ->
                        stringResource(
                            DesignSystemR.string.community_empty_open,
                        )
                    AfterpartyFilter.CLOSED -> stringResource(DesignSystemR.string.community_empty_closed)
                }
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                CommunityEmptyState(text = emptyMessage)
            }
        } else {
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
            ) {
                items(state.items, key = { it.id }) { item ->
                    CommunityAfterpartyRow(item, now) { onAfterpartyClick(item.id) }
                }
                item {
                    when {
                        isListLoading -> CommunityLoading(Modifier.fillMaxWidth().padding(24.dp))
                        state.hasError -> CommunityError()
                    }
                    if (state.loading == null && !state.hasError && state.nextCursor != null) {
                        LaunchedEffect(state.nextCursor) { onMore() }
                    }
                }
            }
        }
    }
}
