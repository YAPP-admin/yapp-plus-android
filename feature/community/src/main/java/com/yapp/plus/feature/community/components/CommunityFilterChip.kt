package com.yapp.plus.feature.community.components

import androidx.compose.runtime.Composable
import com.yapp.plus.core.designsystem.components.chip.YappFilterChip

@Composable
fun CommunityFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    YappFilterChip(label, isSelected, onClick)
}
