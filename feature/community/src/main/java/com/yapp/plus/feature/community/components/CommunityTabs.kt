package com.yapp.plus.feature.community.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.feature.community.model.CommunityTab

@Composable
internal fun CommunityTabs(
    selectedSection: CommunityTab,
    onSelect: (CommunityTab) -> Unit,
) {
    Box(Modifier.fillMaxWidth()) {
        HorizontalDivider(
            modifier = Modifier.align(Alignment.BottomCenter),
            color = YappMainColor.dividerMuted,
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .selectableGroup(),
        ) {
            for (section in CommunityTab.entries) {
                CommunityTab(
                    label = stringResource(section.label),
                    isSelected = section == selectedSection,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(section) },
                )
            }
        }
    }
}
