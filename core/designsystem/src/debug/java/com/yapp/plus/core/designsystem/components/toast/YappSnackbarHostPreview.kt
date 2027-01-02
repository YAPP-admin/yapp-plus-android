package com.yapp.plus.core.designsystem.components.toast

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(widthDp = 393)
@Composable
internal fun YappSnackbarHostPreview() {
    val manager = remember { YappToastManager() }
    val message = stringResource(R.string.impromptu_joined)
    LaunchedEffect(manager) { manager.show(YappToastData(message, showIcon = false)) }
    YappTheme {
        Box(Modifier.height(180.dp)) {
            YappToastHost(
                toastManager = manager,
                variant = YappToastVariant.Snackbar,
                actionText = stringResource(R.string.community_confirm),
            )
        }
    }
}
