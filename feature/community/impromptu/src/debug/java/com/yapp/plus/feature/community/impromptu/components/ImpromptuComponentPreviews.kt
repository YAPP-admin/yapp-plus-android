package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent.Picker
import com.yapp.plus.feature.community.impromptu.R
import com.yapp.plus.feature.community.impromptu.impromptuCreatePreviewState
import com.yapp.plus.feature.community.impromptu.impromptuPreviewData
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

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

@Preview @Composable
internal fun ImpromptuFormFieldPreview() {
    YappTheme { ImpromptuFormField(DSR.string.impromptu_chat_link, isOptional = true) {} }
}

@Preview @Composable
internal fun ImpromptuFormTextPreview() {
    YappTheme { ImpromptuFormTextInput("", DSR.string.impromptu_name_hint, isEnabled = true) {} }
}

@Preview @Composable
internal fun ImpromptuDateTimePreview() {
    val state = LocalContext.current.impromptuCreatePreviewState()
    YappTheme { ImpromptuDateTimeRow(state, isDeadline = false, onEvent = {}) }
}

@Preview @Composable
internal fun ImpromptuPickerPreview() {
    YappTheme {
        ImpromptuPickerField(null, DSR.string.impromptu_select_date, true, Picker.StartsDate, {})
    }
}

@Preview @Composable
internal fun ImpromptuTimeUndecidedPreview() {
    YappTheme { ImpromptuTimeUndecided(isChecked = true, isEnabled = true, onChange = {}) }
}

@Preview @Composable
internal fun ImpromptuFormIconPreview() {
    YappTheme { ImpromptuFormIcon(R.raw.impromptu_camera, Spacing.x6) }
}

@Preview @Composable
internal fun ImpromptuPhotoInputPreview() {
    YappTheme { ImpromptuPhotoInput(null, isEnabled = true, onEvent = {}) }
}
