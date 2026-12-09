package com.yapp.plus.feature.community.afterparty.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialog
import com.yapp.plus.core.designsystem.components.popup.YappAlertDialogVariant
import com.yapp.plus.domain.afterparty.AfterpartyResponse

@Composable
internal fun AfterpartyVoteConfirmationDialog(
    response: AfterpartyResponse,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val responseLabel =
        stringResource(
            if (response ==
                AfterpartyResponse.ATTENDING
            ) {
                R.string.community_attending
            } else {
                R.string.community_absent
            },
        )
    YappAlertDialog(
        title = stringResource(R.string.community_vote_confirmation_title, responseLabel),
        body = stringResource(R.string.community_vote_confirmation_body),
        confirmText = stringResource(R.string.community_vote),
        dismissText = stringResource(R.string.community_cancel),
        onDismissRequest = onDismiss,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        variant = YappAlertDialogVariant.CompactConfirmation,
        compactWidth = 272.dp,
    )
}
