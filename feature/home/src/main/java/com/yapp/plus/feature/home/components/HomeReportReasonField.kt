package com.yapp.plus.feature.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.input.YappTextArea
import com.yapp.plus.domain.attendance.policy.AttendanceReportPolicy
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun HomeReportReasonField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    YappTextArea(
        value = value,
        onValueChange = onValueChange,
        placeholder = stringResource(DesignSystemR.string.home_report_reason_hint),
        modifier = modifier,
        enabled = enabled,
        maxLength = AttendanceReportPolicy.MAX_REASON_LENGTH,
        characterCount = AttendanceReportPolicy.reasonLength(value),
        errorText =
            if (AttendanceReportPolicy.reasonLength(value) > AttendanceReportPolicy.MAX_REASON_LENGTH) {
                stringResource(DesignSystemR.string.home_report_invalid)
            } else {
                null
            },
    )
}
