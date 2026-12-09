package com.yapp.plus.feature.community.afterparty.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.toast.YappToast
import com.yapp.plus.core.designsystem.components.toast.YappToastVariant

@Composable
internal fun SettlementCreatedSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        SettlementCreatedSnackbar(
            text = data.visuals.message,
            actionText = data.visuals.actionLabel,
            onConfirm = data::performAction,
        )
    }
}

@Composable
internal fun SettlementCreatedSnackbar(
    text: String,
    actionText: String?,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    YappToast(
        text = text,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        variant = YappToastVariant.Snackbar,
        showIcon = false,
        actionText = actionText,
        onAction = onConfirm,
    )
}
