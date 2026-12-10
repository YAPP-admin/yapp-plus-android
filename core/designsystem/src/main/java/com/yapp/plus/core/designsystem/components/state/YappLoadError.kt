package com.yapp.plus.core.designsystem.components.state

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography

private const val ERROR_ILLUSTRATION_ASPECT_RATIO = 350f / 170f

@Composable
fun YappLoadError(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp).padding(bottom = 52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.graphic_point_disabled),
            contentDescription = null,
            modifier =
                Modifier
                    .widthIn(max = 350.dp)
                    .fillMaxWidth()
                    .aspectRatio(ERROR_ILLUSTRATION_ASPECT_RATIO),
        )
        Spacer(Modifier.height(6.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            YappText(
                text = stringResource(R.string.yapp_load_error_title),
                style = YappTypography.scaleT7Bold,
                color = YappMainColor.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            YappText(
                text = stringResource(R.string.yapp_load_error_description),
                style = YappTypography.scaleT5Regular,
                color = YappMainColor.textSecondary,
            )
        }
        Spacer(Modifier.height(18.dp))
        YappButton(
            text = stringResource(R.string.yapp_load_error_retry),
            onClick = onRetry,
            variant = YappButtonVariant.SolidNeutral,
            size = YappButtonSize.HomeSecondarySmall,
        )
    }
}
