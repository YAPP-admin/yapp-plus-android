package com.yapp.plus.feature.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.model.HomeAttendanceLocationIssue
import com.yapp.plus.domain.attendance.policy.AttendanceCodePolicy
import com.yapp.plus.feature.home.R
import com.yapp.plus.feature.home.attendance.components.HomeCodeInput
import com.yapp.plus.feature.home.model.HomeInteractionUiState
import com.yapp.plus.feature.home.model.HomeSheet
import com.yapp.plus.core.designsystem.R as DesignSystemR
import com.yapp.plus.feature.home.R as HomeFeatureR

@Composable
internal fun HomeSheetContent(
    state: HomeInteractionUiState,
    onCodeChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    isCheckingLocation: Boolean = false,
    locationIssue: HomeAttendanceLocationIssue? = null,
    onLocationRecovery: (HomeAttendanceLocationIssue) -> Unit = {},
) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        HomeSheetHeading()
        Spacer(Modifier.height(24.dp))
        HomeCodeInput(
            value = state.code,
            onValueChange = onCodeChange,
            isError = state.isInvalidCode,
            enabled = !state.isSubmitting,
            onConfirm = onConfirm,
        )
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(vertical = 10.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val issue = locationIssue
            (issue?.messageResource ?: state.errorResource)?.let {
                HomeSubmissionError(stringResource(it))
            }
            val actionRes = issue?.actionResource
            if (actionRes != null) {
                YappButton(
                    text = stringResource(actionRes),
                    onClick = { onLocationRecovery(issue) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = YappButtonVariant.OutlinedAssistive,
                    size = YappButtonSize.HomeSecondary,
                )
            }
        }
        YappButton(
            text =
                stringResource(
                    when {
                        isCheckingLocation -> HomeFeatureR.string.home_distance_loading
                        state.isSubmitting -> HomeFeatureR.string.home_submitting
                        else -> DesignSystemR.string.home_confirm
                    },
                ),
            onClick = onConfirm,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            enabled =
                state.code.length == AttendanceCodePolicy.LENGTH &&
                    !state.isSubmitting &&
                    state.sheet == HomeSheet.AttendanceCode,
            variant = YappButtonVariant.SolidBrand,
            size = YappButtonSize.CallToAction,
        )
    }
}

@Composable
internal fun HomeSheetHeading() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        YappText(
            stringResource(HomeFeatureR.string.home_code_title),
            YappTypography.scaleT7Bold,
            YappHomeColor.text,
        )
        YappText(
            stringResource(HomeFeatureR.string.home_code_description),
            YappTypography.scaleT4Medium,
            YappHomeColor.muted,
        )
    }
}

@Composable
internal fun HomeSubmissionError(message: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Image(painterResource(R.drawable.home_input_error), null, Modifier.size(16.dp))
        YappText(message, YappTypography.scaleT3Medium, YappHomeColor.error)
    }
}
