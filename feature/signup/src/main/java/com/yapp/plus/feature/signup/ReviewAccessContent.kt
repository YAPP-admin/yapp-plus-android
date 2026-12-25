package com.yapp.plus.feature.signup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.auth.AuthPrimaryAction
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialog
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.feature.signup.model.AuthStatus
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun ReviewAccessContent(
    access: SessionAccess,
    onCheckAgain: () -> Unit,
    onLogout: () -> Unit,
    onWithdraw: () -> Unit,
    onExit: () -> Unit,
    isBusy: Boolean,
    hasOperationFailed: Boolean,
    onErrorDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { if (!isBusy) onExit() }
    var confirmingWithdrawal by rememberSaveable { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val contactUrl = stringResource(DesignSystemR.string.yapp_contact_channel_url)
    val status =
        when (access) {
            SessionAccess.Pending -> AuthStatus.Pending
            SessionAccess.Rejected -> AuthStatus.Rejected
            else -> AuthStatus.ReviewUnavailable
        }

    AuthStatusContent(
        status = status,
        onBack = { if (!isBusy) onExit() },
        onAction = onCheckAgain,
        modifier = modifier,
        bottomActions = {
            ReviewAccessActions(
                isEnabled = !isBusy,
                onCheckAgain = onCheckAgain,
                onContact = { runCatching { uriHandler.openUri(contactUrl) } },
                onLogout = onLogout,
                onWithdraw = { confirmingWithdrawal = true },
            )
        },
    )
    if (confirmingWithdrawal) {
        YappAlertDialog(
            onDismissRequest = { confirmingWithdrawal = false },
            title = stringResource(DesignSystemR.string.settings_account_delete_confirmation),
            body = stringResource(DesignSystemR.string.settings_account_withdrawal_notice),
            confirmText = stringResource(DesignSystemR.string.settings_account_delete),
            dismissText = stringResource(DesignSystemR.string.settings_cancel),
            onConfirm = {
                confirmingWithdrawal = false
                onWithdraw()
            },
            onDismiss = { confirmingWithdrawal = false },
        )
    }
    if (hasOperationFailed) {
        YappAlertDialog(
            onDismissRequest = onErrorDismissed,
            title = stringResource(DesignSystemR.string.auth_review_operation_failed),
            body = stringResource(DesignSystemR.string.auth_review_operation_retry),
            confirmText = stringResource(DesignSystemR.string.settings_confirm),
            dismissText = null,
            onConfirm = onErrorDismissed,
            onDismiss = onErrorDismissed,
        )
    }
}

@Composable
internal fun ReviewAccessActions(
    isEnabled: Boolean,
    onCheckAgain: () -> Unit,
    onContact: () -> Unit,
    onLogout: () -> Unit,
    onWithdraw: () -> Unit,
) {
    Column(Modifier.padding(bottom = 12.dp)) {
        AuthPrimaryAction(
            stringResource(DesignSystemR.string.auth_review_check_again),
            onCheckAgain,
            isEnabled,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            ReviewAccessLink(DesignSystemR.string.auth_contact, onContact, isEnabled)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            ReviewAccessLink(DesignSystemR.string.settings_logout, onLogout, isEnabled)
            ReviewAccessLink(
                DesignSystemR.string.settings_account_withdrawal,
                onWithdraw,
                isEnabled,
            )
        }
    }
}

@Composable
internal fun ReviewAccessLink(
    label: Int,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    TextButton(onClick = onClick, enabled = enabled) {
        YappText(
            text = stringResource(label),
            style = YappTypography.scaleT5Regular,
            color = YappMainColor.textSecondary,
        )
    }
}
