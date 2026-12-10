package com.yapp.plus.feature.board.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.core.ui.mapper.positionLabelRes
import com.yapp.plus.domain.notice.model.NoticeAssignment
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun BoardAssignmentInfo(assignment: NoticeAssignment) {
    val handler = LocalUriHandler.current
    val positionLabels =
        assignment.positions.map { value ->
            val position = UserPosition.entries.firstOrNull { it.name == value }
            position.positionLabelRes()?.let { stringResource(it) } ?: value
        }
    Surface(color = YappMainColor.basement, shape = RoundedCornerShape(8.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BoardAssignmentRow(stringResource(DesignSystemR.string.board_assignment_deadline)) {
                YappText(
                    assignment.deadlineDate.format(AppDateFormatter.yearMonthDayKoreanDayOfWeek),
                    YappTypography.scaleT4Medium,
                    YappMainColor.textSecondary,
                )
            }
            BoardAssignmentRow(stringResource(DesignSystemR.string.board_assignment_positions)) {
                YappText(
                    positionLabels.joinToString(", "),
                    YappTypography.scaleT4Medium,
                    YappMainColor.textSecondary,
                )
            }
            BoardAssignmentRow(stringResource(DesignSystemR.string.board_assignment_method)) {
                Row(
                    Modifier.noRippleClickable {
                        runCatching {
                            handler.openUri(
                                assignment.submissionUrl,
                            )
                        }
                    },
                ) {
                    Icon(
                        painterResource(DesignSystemR.drawable.ic_link),
                        null,
                        Modifier.size(16.dp),
                        tint = YappMainColor.textSecondary,
                    )
                    YappText(
                        assignment.submissionLinkText,
                        YappTypography.scaleT4Medium.copy(
                            textDecoration = TextDecoration.Underline,
                        ),
                        YappMainColor.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
internal fun BoardAssignmentRow(
    label: String,
    value: @Composable () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        YappText(
            label,
            YappTypography.scaleT4Bold,
            YappMainColor.textPrimary,
            Modifier.width(48.dp),
        )
        value()
    }
}
