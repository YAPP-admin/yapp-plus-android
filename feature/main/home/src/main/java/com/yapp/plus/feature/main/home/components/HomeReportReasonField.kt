package com.yapp.plus.feature.main.home.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.attendance.AttendanceReportPolicy
import com.yapp.plus.feature.main.home.R

@Composable
internal fun HomeReportReasonField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 94.dp)
                    .border(1.dp, YappMainColor.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            enabled = enabled,
            textStyle = YappTypography.scaleT5Regular.copy(color = YappMainColor.textPrimary),
            cursorBrush = SolidColor(YappMainColor.textPrimary),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        YappText(
                            text = stringResource(R.string.home_report_reason_hint),
                            style = YappTypography.scaleT5Regular,
                            color = YappMainColor.textFaint,
                        )
                    }
                    innerTextField()
                }
            },
        )
        val countLabel =
            stringResource(
                R.string.home_report_reason_count,
                value.length,
                AttendanceReportPolicy.MAX_REASON_LENGTH,
            )
        Text(
            text =
                buildAnnotatedString {
                    append(countLabel)
                    addStyle(
                        SpanStyle(color = YappMainColor.textPrimary),
                        start = 0,
                        end = countLabel.indexOf(' '),
                    )
                },
            style = YappTypography.scaleT4Medium,
            color = YappMainColor.textSubtle,
        )
    }
}
