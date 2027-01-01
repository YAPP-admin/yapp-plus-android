package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.feature.community.impromptu.ImpromptuDetailAction
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@Composable
internal fun ImpromptuDetailFooter(
    action: ImpromptuDetailAction,
    isEnabled: Boolean,
    onAction: () -> Unit,
) {
    val isJoin = action == ImpromptuDetailAction.Join
    val label = if (isJoin) DSR.string.impromptu_join else DSR.string.impromptu_cancel
    Box {
        HorizontalDivider(color = YappMainColor.divider)
        YappButton(
            text = stringResource(label),
            onClick = onAction,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.x5, vertical = Spacing.x3),
            variant =
                if (isJoin) YappButtonVariant.SolidBrand else YappButtonVariant.SolidNeutralWeak,
            size = YappButtonSize.MainAction,
            enabled = isEnabled,
        )
    }
}
