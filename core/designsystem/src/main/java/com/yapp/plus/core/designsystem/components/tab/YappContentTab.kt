package com.yapp.plus.core.designsystem.components.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleSelectable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
fun YappContentTab(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
    notificationDescription: String? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            modifier
                .heightIn(min = 44.dp)
                .noRippleSelectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.padding(horizontal = horizontalPadding)) {
            YappText(
                text = label,
                style = YappTypography.scaleT5Bold,
                color = if (isSelected) YappMainColor.textPrimary else YappMainColor.textSubtle,
                modifier = Modifier.padding(vertical = 10.dp),
            )
            if (notificationDescription != null) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = 10.dp)
                        .size(6.dp)
                        .background(YappMainColor.brand, CircleShape)
                        .semantics { contentDescription = notificationDescription },
                )
            }
        }
        if (isSelected) {
            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = 2.dp,
                color = YappMainColor.textPrimary,
            )
        }
    }
}
