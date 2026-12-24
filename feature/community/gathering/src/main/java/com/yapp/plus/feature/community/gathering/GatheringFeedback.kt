package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun GatheringFeedback(
    failure: GatheringFailure?,
    isLoading: Boolean,
    onRetry: () -> Unit,
) {
    if (!isLoading && failure == null) return
    Column(
        Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = YappMainColor.brand,
                modifier = Modifier.size(28.dp),
            )
        }
        if (failure != null) {
            val message =
                when (failure) {
                    GatheringFailure.Forbidden -> DesignSystemR.string.gathering_forbidden
                    GatheringFailure.NotFound -> DesignSystemR.string.gathering_not_found
                    GatheringFailure.NotStarted -> DesignSystemR.string.gathering_not_started
                    GatheringFailure.Closed -> DesignSystemR.string.gathering_closed
                    GatheringFailure.Unavailable -> DesignSystemR.string.gathering_error
                }
            YappText(
                stringResource(message),
                YappTypography.scaleT4Regular,
                YappMainColor.textSecondary,
            )
            YappButton(
                stringResource(DesignSystemR.string.gathering_retry),
                onRetry,
                variant = YappButtonVariant.SolidNeutralWeak,
            )
        }
    }
}
