package com.yapp.plus.feature.signup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.auth.model.SessionAccess

@Preview(name = "Approval pending", widthDp = 393, heightDp = 756)
@Composable
private fun ReviewAccessPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        ReviewAccessContent(
            access = SessionAccess.Pending,
            onCheckAgain = {},
            onLogout = {},
            onWithdraw = {},
            onExit = {},
            isBusy = false,
            hasOperationFailed = false,
            onErrorDismissed = {},
        )
    }
}

@Preview(name = "Approval actions", widthDp = 393)
@Composable
private fun ReviewAccessActionsPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        ReviewAccessActions(
            isEnabled = true,
            onCheckAgain = {},
            onContact = {},
            onLogout = {},
            onWithdraw = {},
        )
    }
}

@Preview(name = "Review action link", showBackground = true)
@Composable
private fun ReviewAccessLinkPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        ReviewAccessLink(com.yapp.plus.core.designsystem.R.string.auth_contact, {}, true)
    }
}
