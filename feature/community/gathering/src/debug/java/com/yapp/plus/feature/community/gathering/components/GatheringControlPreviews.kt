package com.yapp.plus.feature.community.gathering.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true)
@Composable
internal fun GatheringPostMenuPreview() {
    YappTheme { GatheringPostMenu(enabled = true, onDelete = {}) }
}

@Preview(showBackground = true)
@Composable
internal fun GatheringBadgePreview() {
    YappTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GatheringBadge(
                text = "소모임",
                background = YappMainColor.informativeWeak,
                foreground = YappMainColor.session,
            )
            GatheringBadge(
                text = "소모임장",
                background = YappMainColor.brandWeakSurface,
                foreground = YappMainColor.brandContrast,
            )
        }
    }
}
