package com.yapp.plus.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.input.YappTextField
import com.yapp.plus.core.designsystem.components.input.YappTextFieldVariant
import com.yapp.plus.core.designsystem.components.main.YappMainHeader
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheetHandle
import com.yapp.plus.core.designsystem.components.toast.YappToast
import com.yapp.plus.core.designsystem.components.toast.YappToastVariant
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.designsystem.theme.YappTypography

@Preview(widthDp = 393)
@Composable
private fun HomeHeaderVariantPreview() {
    YappTheme {
        YappMainHeader(
            title = stringResource(R.string.yapp_preview_home_title),
            iconResource = R.drawable.ic_notification,
            horizontalPadding = 16.dp,
            iconTint = YappHomeColor.subtle,
            leadingContent = { Image(painterResource(R.drawable.graphic_yapp_logo), null) },
        )
    }
}

@Preview(widthDp = 361)
@Composable
private fun HomeButtonVariantsPreview() {
    YappTheme {
        Column {
            YappButton(
                text = stringResource(R.string.yapp_preview_home_confirm),
                onClick = {},
                modifier = Modifier.heightIn(min = 52.dp),
                variant = YappButtonVariant.SolidBrand,
                size = YappButtonSize.CallToAction,
            )
            YappButton(stringResource(R.string.yapp_preview_home_check_in), {
            }, variant = YappButtonVariant.HomeAttendance, size = YappButtonSize.HomeSecondary)
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                YappButton(
                    text = stringResource(R.string.yapp_preview_home_attended),
                    onClick = {},
                    variant = YappButtonVariant.HomeAttendance,
                    size = YappButtonSize.HomeSecondarySmall,
                    enabled = false,
                )
            }
        }
    }
}

@Preview(widthDp = 373)
@Composable
private fun HomeSheetHandlePreview() {
    YappTheme { YappBottomSheetHandle(contentDescription = null, isHome = true) }
}

@Preview(widthDp = 361)
@Composable
private fun ReportSnackbarPreview() {
    YappTheme {
        YappToast(
            text = stringResource(R.string.yapp_preview_home_report_complete),
            variant = YappToastVariant.Snackbar,
            modifier = Modifier.fillMaxWidth(),
            showIcon = false,
            actionText = stringResource(R.string.yapp_preview_home_confirm),
        )
    }
}

@Preview(widthDp = 373)
@Composable
private fun HomeReasonInputVariantPreview() {
    YappTheme {
        YappTextField(
            value = "",
            onValueChange = {},
            title = null,
            placeholder = stringResource(R.string.yapp_preview_home_reason_hint),
            modifier = Modifier.padding(18.dp),
            variant = YappTextFieldVariant.Auth,
            textStyle = YappTypography.scaleT5Medium,
        )
    }
}
