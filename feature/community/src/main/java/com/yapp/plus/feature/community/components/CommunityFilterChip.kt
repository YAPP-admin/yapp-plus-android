package com.yapp.plus.feature.community.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleSelectable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
fun CommunityFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val background = if (isSelected) YappMainColor.neutralSolid else YappMainColor.neutralWeakAlpha
    Box(
        modifier =
            Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 36.dp)
                .clip(RoundedCornerShape(50))
                .background(background)
                .noRippleSelectable(
                    selected = isSelected,
                    role = Role.RadioButton,
                    onClick = onClick,
                ).padding(horizontal = 14.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        YappText(
            text = label,
            style = YappTypography.scaleT4Medium,
            color = if (isSelected) YappMainColor.surface else YappMainColor.textPrimary,
        )
    }
}
