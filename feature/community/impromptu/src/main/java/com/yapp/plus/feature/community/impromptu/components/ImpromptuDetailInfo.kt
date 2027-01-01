package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing
import com.yapp.plus.core.designsystem.theme.YappTypography as Typography

private val OPEN_CHAT_BUTTON_MIN_WIDTH = 55.dp

@Composable
internal fun ImpromptuDetailInfo(
    detail: ImpromptuDetail,
    onOpenChat: (String) -> Unit,
) {
    val card = detail.card
    val isRecruiting = card.isRecruiting
    val background = if (isRecruiting) YappMainColor.assignmentWeak else YappMainColor.basement
    val foreground = if (isRecruiting) YappMainColor.assignment else YappMainColor.textSecondary
    val labelWidth = Spacing.x16 * LocalDensity.current.fontScale
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = Spacing.x5,
                    end = Spacing.x5,
                    top = Spacing.x3_5,
                    bottom = Spacing.x6,
                ),
        verticalArrangement = Arrangement.spacedBy(Spacing.x4),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.x2)) {
            ImpromptuBadge(
                text =
                    stringResource(
                        if (isRecruiting) {
                            DSR.string.gathering_recruiting
                        } else {
                            DSR.string.gathering_recruitment_closed
                        },
                    ),
                background = background,
                foreground = foreground,
            )
            YappText(card.title, Typography.scaleT8Bold, YappMainColor.textPrimary)
            YappText(card.body, Typography.scaleT4Regular, YappMainColor.textSecondary)
        }
        HorizontalDivider(color = YappMainColor.divider)
        val time = card.startsTime
        val date =
            if (time == null) {
                stringResource(DSR.string.gathering_time_undecided)
            } else {
                stringResource(
                    DSR.string.impromptu_date_time,
                    AppDateFormatter.yearMonthDayDotDayOfWeek.format(card.startsDate),
                    AppDateFormatter.timeHourMinute.format(time),
                )
            }
        val rows =
            listOf(
                DSR.string.impromptu_date to date,
                DSR.string.impromptu_capacity to
                    stringResource(
                        DSR.string.impromptu_count,
                        card.participantCount,
                        card.capacity,
                    ),
                DSR.string.impromptu_deadline to
                    AppDateFormatter.seoulMonthDayDotDayOfWeekTime
                        .format(detail.manuallyClosedAt ?: detail.recruitmentDeadlineAt),
            )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.x2)) {
            for ((label, value) in rows) {
                Row(
                    modifier = Modifier.heightIn(min = Spacing.x5),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.x4),
                ) {
                    YappText(
                        stringResource(label),
                        Typography.scaleT4Medium,
                        YappMainColor.textSubtle,
                        Modifier.width(labelWidth),
                    )
                    YappText(value, Typography.scaleT4Medium, YappMainColor.textPrimary)
                }
            }
        }
        detail.openChatUrl?.takeIf { it.isNotBlank() }?.let { ImpromptuOpenChat(it, onOpenChat) }
    }
}

@Composable
internal fun ImpromptuOpenChat(
    url: String,
    onOpen: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(YappRadius.r2_5),
        border = BorderStroke(DividerDefaults.Thickness, YappMainColor.border),
        color = YappMainColor.surface,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(DividerDefaults.Thickness)
                    .padding(horizontal = Spacing.x4, vertical = Spacing.x3_5),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.x3),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.x0_5)) {
                YappText(
                    stringResource(DSR.string.impromptu_open_chat),
                    Typography.scaleT5Medium,
                    YappMainColor.textPrimary,
                )
                YappText(
                    url,
                    Typography.scaleT4Regular,
                    YappMainColor.textSubtle,
                    textDecoration = TextDecoration.Underline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                YappButton(
                    stringResource(DSR.string.impromptu_enter),
                    { onOpen(url) },
                    modifier = Modifier.widthIn(min = OPEN_CHAT_BUTTON_MIN_WIDTH),
                    variant = YappButtonVariant.OutlinedAssistive,
                    size = YappButtonSize.CompactAction,
                )
            }
        }
    }
}
