package com.yapp.plus.feature.community.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.tab.YappContentTab

@Composable
fun CommunityTab(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
    notificationDescription: String? = null,
    onClick: () -> Unit,
) {
    YappContentTab(label, isSelected, modifier, horizontalPadding, notificationDescription, onClick)
}
