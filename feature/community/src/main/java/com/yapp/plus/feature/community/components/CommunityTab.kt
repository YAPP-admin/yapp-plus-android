package com.yapp.plus.feature.community.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleSelectable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
fun CommunityTab(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            modifier
                .heightIn(min = 44.dp)
                .noRippleSelectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        YappText(
            text = label,
            style = YappTypography.scaleT5Bold,
            color = if (isSelected) YappMainColor.textPrimary else YappMainColor.textSubtle,
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 10.dp),
        )
        if (isSelected) {
            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = 2.dp,
                color = YappMainColor.textPrimary,
            )
        }
    }
}
