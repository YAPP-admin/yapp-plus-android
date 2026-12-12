package com.yapp.plus.feature.my.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.feature.my.R
import com.yapp.plus.feature.my.model.MyAttendanceScoreState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun MyAttendanceSummary(
    state: MyAttendanceScoreState,
    onRulesClick: () -> Unit,
    onRetry: (() -> Unit)? = null,
) {
    val content = state as? MyAttendanceScoreState.Content
    val emptyValue = stringResource(DesignSystemR.string.my_empty_value)
    when (state) {
        MyAttendanceScoreState.Loading ->
            MyStatsCard(
                title = stringResource(DesignSystemR.string.my_attendance_summary),
                valueLabel = stringResource(DesignSystemR.string.my_total_score),
                value = null,
                entries =
                    listOf(
                        stringResource(DesignSystemR.string.my_status_present) to "",
                        stringResource(DesignSystemR.string.my_status_late) to "",
                        stringResource(DesignSystemR.string.my_status_absent) to "",
                        stringResource(DesignSystemR.string.my_late_exemption) to "",
                    ),
                modifier = Modifier.padding(horizontal = 20.dp),
                isLoading = true,
                titleAction = {
                    Image(
                        painter = painterResource(R.drawable.ic_attendance_rules),
                        contentDescription = stringResource(DesignSystemR.string.my_attendance_rules),
                        modifier =
                            Modifier.size(20.dp).noRippleClickable(
                                role = Role.Button,
                                onClick = onRulesClick,
                            ),
                    )
                },
            )
        MyAttendanceScoreState.Error ->
            MyRequestState(
                message = stringResource(DesignSystemR.string.my_score_error),
                onRetry = onRetry,
            )
        MyAttendanceScoreState.Ineligible, is MyAttendanceScoreState.Content ->
            MyStatsCard(
                title = stringResource(DesignSystemR.string.my_attendance_summary),
                valueLabel = stringResource(DesignSystemR.string.my_total_score),
                value =
                    content?.score?.let { stringResource(DesignSystemR.string.my_score, it.totalScore) }
                        ?: emptyValue,
                entries =
                    listOf(
                        stringResource(DesignSystemR.string.my_status_present) to
                            (content?.score?.attendanceCount?.toString() ?: emptyValue),
                        stringResource(DesignSystemR.string.my_status_late) to
                            (content?.score?.lateCount?.toString() ?: emptyValue),
                        stringResource(DesignSystemR.string.my_status_absent) to
                            (content?.score?.absentCount?.toString() ?: emptyValue),
                        stringResource(DesignSystemR.string.my_late_exemption) to
                            (content?.lateExemptionCount?.toString() ?: emptyValue),
                    ),
                modifier = Modifier.padding(horizontal = 20.dp),
                isLoading = false,
                titleAction = {
                    Image(
                        painter = painterResource(R.drawable.ic_attendance_rules),
                        contentDescription = stringResource(DesignSystemR.string.my_attendance_rules),
                        modifier =
                            Modifier.size(20.dp).noRippleClickable(
                                role = Role.Button,
                                onClick = onRulesClick,
                            ),
                    )
                },
            )
    }
}
