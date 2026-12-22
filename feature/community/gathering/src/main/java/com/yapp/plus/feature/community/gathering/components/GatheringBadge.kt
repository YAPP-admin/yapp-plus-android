package com.yapp.plus.feature.community.gathering.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
internal fun GatheringBadge(
    text: String,
    background: Color,
    foreground: Color,
) {
    Box(
        modifier =
            Modifier
                .background(background, RoundedCornerShape(4.dp))
                .heightIn(min = 20.dp)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        YappText(text, YappTypography.scaleT1Bold, foreground)
    }
}
