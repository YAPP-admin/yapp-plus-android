package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.community.impromptu.impromptuPreviewData
import com.yapp.plus.core.designsystem.R as DSR

@Preview @Composable
internal fun ImpromptuInfoPreview() {
    YappTheme { ImpromptuDetailInfo(LocalContext.current.impromptuPreviewData().detail, {}) }
}

@Preview @Composable
internal fun ImpromptuParticipantPreview() {
    YappTheme {
        ImpromptuParticipantRow(
            LocalContext.current
                .impromptuPreviewData()
                .participants
                .first(),
            generationNumber = 29,
        )
    }
}

@Preview @Composable
internal fun ImpromptuHeaderPreview() {
    YappTheme { ImpromptuDetailHeader(canManage = true, onBack = {}, onManage = {}) }
}

@Preview @Composable
internal fun ImpromptuOpenChatPreview() {
    YappTheme {
        ImpromptuOpenChat(
            stringResource(DSR.string.impromptu_preview_chat),
            {},
        )
    }
}

@Preview @Composable
internal fun ImpromptuBadgePreview() {
    YappTheme {
        ImpromptuBadge(
            stringResource(DSR.string.impromptu_host),
            background = YappMainColor.brandWeakSurface,
            foreground = YappMainColor.brandContrast,
        )
    }
}
