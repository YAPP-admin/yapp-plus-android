package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.community.impromptu.ImpromptuDetailAction
import com.yapp.plus.feature.community.impromptu.ImpromptuMembersState
import com.yapp.plus.feature.community.impromptu.impromptuDetailPreviewState

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuFooterPreview() {
    YappTheme { ImpromptuDetailFooter(ImpromptuDetailAction.Join, isEnabled = true, onAction = {}) }
}

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuMembersHeaderPreview() {
    val members = LocalContext.current.impromptuDetailPreviewState().members
    YappTheme { ImpromptuMembersHeader(members as ImpromptuMembersState.Content) }
}

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuLoadingPreview() {
    YappTheme { ImpromptuFeedback(isLoading = true, onRetry = {}) }
}

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuErrorPreview() {
    YappTheme { ImpromptuFeedback(isLoading = false, onRetry = {}) }
}

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuCoverPreview() {
    YappTheme { ImpromptuCover("file:///unavailable-impromptu-cover", {}) }
}

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuJoinDialogPreview() {
    YappTheme {
        ImpromptuParticipationDialog(ImpromptuDetailAction.Join, onConfirm = {}, onDismiss = {})
    }
}

@Preview(widthDp = 393)
@Composable
internal fun ImpromptuCancelDialogPreview() {
    YappTheme {
        ImpromptuParticipationDialog(ImpromptuDetailAction.Cancel, onConfirm = {}, onDismiss = {})
    }
}
