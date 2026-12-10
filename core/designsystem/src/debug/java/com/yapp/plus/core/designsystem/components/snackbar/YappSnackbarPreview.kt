package com.yapp.plus.core.designsystem.components.snackbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true)
@Composable
private fun YappSnackbarPreview() =
    YappTheme {
        YappSnackbar(
            text = "참석으로 제출했어요",
            actionText = "확인",
            onConfirm = {},
        )
    }
