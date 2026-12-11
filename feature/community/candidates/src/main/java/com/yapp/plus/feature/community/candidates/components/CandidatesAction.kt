package com.yapp.plus.feature.community.candidates.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.theme.YappMainColor

@Composable
internal fun CandidatesAction(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column {
        HorizontalDivider(color = YappMainColor.divider)
        YappButton(
            text = text,
            onClick = onClick,
            variant = YappButtonVariant.BrandAction,
            size = YappButtonSize.MainAction,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
}
