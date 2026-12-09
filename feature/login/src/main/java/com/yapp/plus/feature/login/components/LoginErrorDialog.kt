package com.yapp.plus.feature.login.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.auth.AuthErrorDialog

@Composable
fun LoginErrorDialog(
    onDismiss: () -> Unit,
    onReport: () -> Unit,
) {
    AuthErrorDialog(
        title = stringResource(R.string.auth_error_title),
        body = stringResource(R.string.auth_error_description),
        dismissText = stringResource(R.string.auth_close),
        reportText = stringResource(R.string.auth_report),
        onDismiss = onDismiss,
        onReport = onReport,
    )
}
