package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun GatheringCreateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    YappClickableSurface(
        onClick = onClick,
        color = YappMainColor.neutralSolid,
        shape = YappRadius.full,
        modifier = modifier.shadow(3.dp, YappRadius.full),
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GatheringGraphic(R.raw.gathering_add, null, Modifier.size(16.dp))
            YappText(
                stringResource(DesignSystemR.string.gathering_create),
                YappTypography.scaleT5Bold,
                YappMainColor.surface,
            )
        }
    }
}
