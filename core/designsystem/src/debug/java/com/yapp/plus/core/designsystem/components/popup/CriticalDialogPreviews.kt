package com.yapp.plus.core.designsystem.components.popup

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun CriticalDialogPreview() {
    YappTheme {
        YappAlertDialog(
            onDismissRequest = {},
            title = "탈퇴하시겠어요?",
            body = "탈퇴 전 안내를 확인해 주세요.",
            confirmText = "탈퇴하기",
            dismissText = "취소",
            onConfirm = {},
            onDismiss = {},
            variant = YappAlertDialogVariant.CompactCritical,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CriticalActionButtonPreview() {
    YappTheme {
        YappPopupActionButton(
            text = "탈퇴하기",
            primary = true,
            height = 44.dp,
            modifier = Modifier.width(120.dp),
            variant = YappAlertDialogVariant.CompactCritical,
            onClick = {},
        )
    }
}

@Preview(widthDp = 393, heightDp = 852, showBackground = true)
@Composable
private fun CriticalConfirmationPreview() {
    YappTheme {
        YappAlertDialog(
            onDismissRequest = {},
            title = "활동 인증을 삭제할까요?",
            body = "삭제한 게시물은 되돌릴 수 없어요.",
            confirmText = "삭제",
            dismissText = "취소",
            onConfirm = {},
            onDismiss = {},
            variant = YappAlertDialogVariant.CompactCriticalConfirmation,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CriticalConfirmationButtonPreview() {
    YappTheme {
        YappPopupActionButton(
            text = "삭제",
            primary = true,
            height = 40.dp,
            modifier = Modifier.width(112.dp),
            variant = YappAlertDialogVariant.CompactCriticalConfirmation,
            onClick = {},
        )
    }
}
