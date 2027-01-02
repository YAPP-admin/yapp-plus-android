package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialog
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialogVariant
import com.yapp.plus.feature.community.impromptu.ImpromptuDetailAction
import com.yapp.plus.core.designsystem.R as DSR

@Composable
internal fun ImpromptuParticipationDialog(
    action: ImpromptuDetailAction,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isJoin = action == ImpromptuDetailAction.Join
    val title =
        if (isJoin) DSR.string.impromptu_join_confirm else DSR.string.impromptu_cancel_confirm
    YappAlertDialog(
        title = stringResource(title),
        body = if (isJoin) null else stringResource(DSR.string.impromptu_cancel_description),
        confirmText =
            stringResource(
                if (isJoin) DSR.string.impromptu_join else DSR.string.impromptu_cancel_action,
            ),
        dismissText =
            stringResource(
                if (isJoin) DSR.string.gathering_cancel else DSR.string.gathering_close,
            ),
        onDismissRequest = onDismiss,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        variant = YappAlertDialogVariant.CompactConfirmation,
    )
}
