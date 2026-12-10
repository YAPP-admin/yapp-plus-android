package com.yapp.plus.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.input.YappSelectBox
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.feature.home.model.HomeInteractionUiState
import com.yapp.plus.feature.home.model.HomeSheet
import com.yapp.plus.feature.home.R as HomeFeatureR

@Composable
internal fun HomeReportSheet(
    state: HomeInteractionUiState,
    onTypeSelected: (AttendanceReportType) -> Unit,
    onReasonChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    canSubmit: Boolean = true,
    unavailableMessage: Int? = null,
    selectedTypes: Set<AttendanceReportType> = setOfNotNull(state.reportType),
    hasReportLoadError: Boolean = false,
) {
    val selecting = state.sheet == HomeSheet.ReportType
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val title =
                if (selecting) {
                    stringResource(HomeFeatureR.string.home_report_title)
                } else {
                    stringResource(
                        HomeFeatureR.string.home_report_reason_title,
                        selectedTypes
                            .ifEmpty { setOf(AttendanceReportType.LATE) }
                            .map { stringResource(reportLabel(it)) }
                            .joinToString(" · "),
                    )
                }
            YappText(title, YappTypography.scaleT7Bold, YappMainColor.textPrimary)
            if (selecting) {
                YappText(
                    stringResource(HomeFeatureR.string.home_report_description),
                    YappTypography.scaleT4Medium,
                    YappMainColor.textSecondary,
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(if (selecting) 20.dp else 10.dp),
        ) {
            if (selecting) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AttendanceReportType.entries.forEach { type ->
                        HomeReportOption(type, type in selectedTypes) { onTypeSelected(type) }
                    }
                }
            } else {
                HomeReportReasonField(
                    value = state.reportReason,
                    onValueChange = onReasonChanged,
                    enabled = !state.isSubmitting,
                )
            }
            (unavailableMessage ?: state.errorResource)?.let { message ->
                HomeSubmissionError(stringResource(message))
            }
            YappButton(
                stringResource(
                    if (state.isSubmitting) HomeFeatureR.string.home_submitting else R.string.home_confirm,
                ),
                onConfirm,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                variant = YappButtonVariant.BrandAction,
                size = YappButtonSize.CallToAction,
                enabled =
                    canSubmit &&
                        !state.isSubmitting &&
                        selectedTypes.isNotEmpty() &&
                        !hasReportLoadError &&
                        (selecting || state.isReportReasonValid),
            )
        }
    }
}

@Composable
internal fun HomeReportOption(
    type: AttendanceReportType,
    selected: Boolean,
    onClick: () -> Unit,
) {
    YappSelectBox(
        label = stringResource(reportLabel(type)),
        selected = selected,
        onClick = onClick,
        selectionRole = Role.Checkbox,
    )
}

private fun reportLabel(type: AttendanceReportType): Int =
    when (type) {
        AttendanceReportType.LATE -> HomeFeatureR.string.home_report_late
        AttendanceReportType.EARLY_LEAVE -> HomeFeatureR.string.home_report_early_leave
        AttendanceReportType.ABSENT -> HomeFeatureR.string.home_report_absent
    }
