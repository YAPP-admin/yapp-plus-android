package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.designsystem.R as DSR

@Composable
internal fun ImpromptuFeedback(
    isLoading: Boolean,
    onRetry: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(YappSpacing.x5),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = YappMainColor.brand,
                modifier = Modifier.size(YappSpacing.x7),
            )
        } else {
            YappText(
                stringResource(DSR.string.gathering_error),
                YappTypography.scaleT4Regular,
                YappMainColor.textSecondary,
            )
            YappButton(
                stringResource(DSR.string.gathering_retry),
                onRetry,
                variant = YappButtonVariant.SolidNeutralWeak,
            )
        }
    }
}
