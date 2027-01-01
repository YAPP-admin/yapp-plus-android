package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
internal fun ImpromptuBadge(
    text: String,
    background: Color,
    foreground: Color,
) {
    Box(
        modifier =
            Modifier
                .heightIn(min = YappSpacing.x5)
                .background(background, RoundedCornerShape(YappRadius.r1)),
        contentAlignment = Alignment.Center,
    ) {
        YappText(
            text,
            YappTypography.scaleT1Bold,
            foreground,
            Modifier.padding(horizontal = YappSpacing.x1_5, vertical = YappSpacing.x0_5),
        )
    }
}
