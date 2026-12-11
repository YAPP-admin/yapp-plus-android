package com.yapp.plus.feature.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialog
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialogVariant

@Composable
internal fun RequiredUpdateDialog(onUpdate: () -> Unit) {
    YappAlertDialog(
        title = stringResource(R.string.required_update_title),
        body = stringResource(R.string.required_update_body),
        confirmText = stringResource(R.string.required_update_confirm),
        dismissText = null,
        onDismissRequest = {},
        onConfirm = onUpdate,
        onDismiss = {},
        variant = YappAlertDialogVariant.CompactConfirmation,
    )
}
