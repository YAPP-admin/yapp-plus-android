package com.yapp.plus.feature.main.my.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.main.my.model.MyAttendanceStatus

@Composable
internal fun MyAttendanceBadge(status: MyAttendanceStatus) {
    val (background, foreground) =
        when (status) {
            MyAttendanceStatus.Absent,
            MyAttendanceStatus.UnexcusedAbsence,
            MyAttendanceStatus.UnexcusedLateOneHour,
            MyAttendanceStatus.UnexcusedLateThreeHours,
            MyAttendanceStatus.UnexcusedEarlyLeaveOneHour,
            MyAttendanceStatus.UnexcusedEarlyLeaveThreeHours,
            MyAttendanceStatus.Rejected,
            -> YappMainColor.criticalWeak to YappMainColor.critical

            MyAttendanceStatus.Late,
            MyAttendanceStatus.LateOneHour,
            MyAttendanceStatus.LateThreeHours,
            MyAttendanceStatus.EarlyLeave,
            MyAttendanceStatus.EarlyLeaveOneHour,
            MyAttendanceStatus.EarlyLeaveThreeHours,
            -> YappMainColor.warningWeak to YappMainColor.warning

            else -> YappMainColor.basement to YappMainColor.textSecondary
        }
    Surface(color = background, shape = RoundedCornerShape(4.dp)) {
        YappText(
            text = stringResource(status.label),
            style = YappTypography.scaleT2Bold,
            color = foreground,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
