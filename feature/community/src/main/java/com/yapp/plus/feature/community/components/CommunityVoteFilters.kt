package com.yapp.plus.feature.community.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter

@Composable
internal fun CommunityVoteFilters(
    selectedFilter: AfterpartyFilter,
    onFilter: (AfterpartyFilter) -> Unit,
) {
    FlowRow(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp)
                .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (filter in AfterpartyFilter.entries) {
            CommunityFilterChip(
                label = stringResource(filter.label()),
                isSelected = filter == selectedFilter,
                onClick = { onFilter(filter) },
            )
        }
    }
}

private fun AfterpartyFilter.label(): Int =
    when (this) {
        AfterpartyFilter.ALL -> R.string.community_all
        AfterpartyFilter.OPEN -> R.string.community_open
        AfterpartyFilter.CLOSED -> R.string.community_closed
    }
