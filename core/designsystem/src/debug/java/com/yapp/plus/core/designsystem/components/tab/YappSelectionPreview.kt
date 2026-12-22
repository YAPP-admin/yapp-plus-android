package com.yapp.plus.core.designsystem.components.tab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.chip.YappFilterChip
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true)
@Composable
private fun ContentTabPreview() {
    YappTheme {
        Row {
            YappContentTab(label = "참여자", isSelected = true, onClick = {})
            YappContentTab(label = "활동 인증", isSelected = false, onClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterChipPreview() {
    YappTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            YappFilterChip(label = "전체", isSelected = true, onClick = {})
            YappFilterChip(label = "소모임", isSelected = false, onClick = {})
        }
    }
}
