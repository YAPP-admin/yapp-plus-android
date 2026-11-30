package com.yapp.plus.feature.main.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.input.YappTextArea
import com.yapp.plus.domain.attendance.AttendanceReportPolicy
import com.yapp.plus.feature.main.home.R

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
        placeholder = stringResource(R.string.home_report_reason_hint),
        modifier = modifier,
        enabled = enabled,
        maxLength = AttendanceReportPolicy.MAX_REASON_LENGTH,
        characterCount = AttendanceReportPolicy.reasonLength(value),
    )
}
