package com.yapp.plus.feature.community.settlement.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.components.toast.YappToast
import com.yapp.plus.core.designsystem.components.toast.YappToastVariant
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.community.R
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DesignSystemR

fun settlementListDate(
    instant: Instant,
    now: Instant = Instant.now(),
): String {
    val date = instant.atZone(SEOUL_ZONE)
    return instant.formatSettlementDate(date.year == now.atZone(SEOUL_ZONE).year)
}

@Composable
fun SettlementEventInfo(
    detail: AfterpartyDetail,
    showDeadline: Boolean,
    @StringRes endedLabel: Int = DesignSystemR.string.community_ended,
    proofContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(YappMainColor.surface)
                .padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (detail.state == AfterpartyState.ENDED) {
                SettlementBadge(stringResource(endedLabel))
            }
            if (detail.state == AfterpartyState.CLOSED) {
                SettlementBadge(stringResource(DesignSystemR.string.community_closed))
            }
            YappText(detail.title, YappTypography.scaleT8Bold, YappMainColor.textPrimary)
            YappText(detail.content, YappTypography.scaleT4Regular, YappMainColor.textSecondary)
            detail.hyperlink?.let { AfterpartyExternalLink(it) }
        }
        HorizontalDivider(color = YappMainColor.divider)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettlementEventDate(DesignSystemR.string.community_meeting_date, detail.schedule.startsAt)
            if (showDeadline) {
                SettlementEventDate(DesignSystemR.string.community_settlement_deadline, detail.schedule.deadline)
            }
            proofContent?.invoke()
        }
    }
}

@Composable
internal fun AfterpartyExternalLink(link: String) {
    val handler = LocalUriHandler.current
    YappText(
        text = link,
        style = YappTypography.scaleT4Medium.copy(textDecoration = TextDecoration.Underline),
        color = YappMainColor.textSecondary,
        modifier = Modifier.noRippleClickable { runCatching { handler.openUri(link) } },
    )
}

@Composable
private fun SettlementEventDate(
    label: Int,
    instant: Instant,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        YappText(
            stringResource(label),
            YappTypography.scaleT4Medium,
            YappMainColor.textSubtle,
            Modifier.width(64.dp),
        )
        YappText(
            instant.formatSettlementDate(sameYear = false),
            YappTypography.scaleT4Medium,
            YappMainColor.textSecondary,
        )
    }
}

@Composable
fun SettlementBadge(
    text: String,
    color: Color = YappMainColor.textSecondary,
    background: Color = YappMainColor.basement,
) {
    Box(
        modifier =
            Modifier
                .heightIn(min = 20.dp)
                .background(background, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        YappText(text, YappTypography.scaleT1Bold, color)
    }
}

@Composable
fun SettlementPaymentBadge(status: SettlementPaymentStatus) {
    val paid = status == SettlementPaymentStatus.PAID
    SettlementBadge(
        text = stringResource(status.label()),
        color = if (paid) YappMainColor.assignment else YappMainColor.critical,
        background = if (paid) YappMainColor.assignmentWeak else YappMainColor.criticalWeak,
    )
}

@Composable
fun SettlementCallout(
    text: String,
    background: Color = YappMainColor.basement,
    foreground: Color = YappMainColor.textPrimary,
    @DrawableRes iconResource: Int = R.drawable.ic_settlement_notice,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .background(background, RoundedCornerShape(10.dp))
                .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(iconResource),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        YappText(text, YappTypography.scaleT4Regular, foreground)
    }
}

@Composable
fun SettlementNotice(
    text: String,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    YappToast(
        text = text,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        showIcon = false,
        variant = YappToastVariant.Home,
        actionText = if (onDismiss == null) null else stringResource(DesignSystemR.string.community_confirm),
        onAction = { onDismiss?.invoke() },
    )
}

private fun Instant.formatSettlementDate(sameYear: Boolean): String {
    val formatter =
        if (sameYear) {
            AppDateFormatter.seoulMonthDayDotDayOfWeekTime
        } else {
            AppDateFormatter.seoulYearMonthDayDotDayOfWeekTime
        }
    return formatter.format(this)
}
