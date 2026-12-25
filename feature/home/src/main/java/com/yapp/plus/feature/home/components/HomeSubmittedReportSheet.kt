package com.yapp.plus.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.Instant
import java.time.format.DateTimeFormatter

@Composable
internal fun HomeSubmittedReportSheet(
    types: Set<AttendanceReportType>,
    reason: String?,
    submittedAt: Instant?,
    onEdit: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
    ) {
        YappText(
            text = stringResource(R.string.home_report_submitted_title),
            style = YappTypography.scaleT7Bold,
            color = YappMainColor.textPrimary,
        )
        YappText(
            text = stringResource(R.string.home_report_submitted_description),
            style = YappTypography.scaleT4Medium,
            color = YappMainColor.textSecondary,
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AttendanceReportType.entries.filter { it in types }.forEach { type ->
                YappText(
                    text = stringResource(reportTypeLabel(type)),
                    style = YappTypography.scaleT4Bold,
                    color = YappMainColor.brand,
                    modifier =
                        Modifier
                            .background(YappHomeColor.reportBadge, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 5.5.dp),
                )
            }
        }
        submittedAt?.let {
            YappText(
                text = it.atZone(SEOUL_ZONE).format(DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")),
                style = YappTypography.scaleT4Medium,
                color = YappMainColor.textSecondary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        YappText(
            text =
                reason?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.home_report_reason_missing),
            style = YappTypography.body2NormalRegular.copy(letterSpacing = 0.sp),
            color = YappMainColor.textPrimary,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 94.dp)
                    .background(YappMainColor.basement, RoundedCornerShape(12.dp))
                    .padding(16.dp),
        )
        Spacer(Modifier.height(24.dp))
        YappButton(
            text = stringResource(R.string.home_report_edit),
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth(),
            variant = YappButtonVariant.BrandAction,
            size = YappButtonSize.MainAction,
        )
    }
}

private fun reportTypeLabel(type: AttendanceReportType): Int =
    when (type) {
        AttendanceReportType.LATE -> R.string.home_report_late
        AttendanceReportType.EARLY_LEAVE -> R.string.home_report_early_leave
        AttendanceReportType.ABSENT -> R.string.home_report_absent
    }
