package com.yapp.plus.core.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
fun YappField(
    modifier: Modifier = Modifier,
    label: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    characterCount: Int? = null,
    maxLength: Int? = null,
    invalid: Boolean = errorText != null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.x2),
    ) {
        label?.let {
            YappText(
                it,
                YappTypography.scaleT4Medium,
                YappMainColor.textPrimary,
                Modifier.padding(horizontal = YappSpacing.x0_5),
            )
        }
        content()
        YappFieldFooter(
            helperText = helperText,
            errorText = errorText,
            characterCount = characterCount,
            maxLength = maxLength,
            invalid = invalid,
        )
    }
}
