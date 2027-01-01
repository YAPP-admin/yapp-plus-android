package com.yapp.plus.core.designsystem.components.button

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview @Composable
internal fun CompactActionPreview() {
    YappTheme {
        YappButton(
            stringResource(R.string.impromptu_enter),
            {},
            variant = YappButtonVariant.OutlinedAssistive,
            size = YappButtonSize.CompactAction,
        )
    }
}
