package com.yapp.plus.feature.community.afterparty.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheet
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheetVariant
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyResponse
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.community.R
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun AfterpartyVoteEditSheet(
    selected: AfterpartyResponse,
    currentResponse: AfterpartyResponse,
    submitting: Boolean,
    failure: AfterpartyFailure?,
    onSelected: (AfterpartyResponse) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    startsAt: java.time.Instant = java.time.Instant.now(),
) {
    YappBottomSheet(
        onDismissRequest = onDismiss,
        onConfirm = onSubmit,
        onDismiss = onDismiss,
        title = null,
        body = null,
        confirmText = null,
        dismissText = null,
        showHandle = true,
        showActions = false,
        variant = YappBottomSheetVariant.Home,
        isDismissible = !submitting,
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                YappText(
                    stringResource(DesignSystemR.string.community_edit_response_title),
                    YappTypography.scaleT7Bold,
                    YappMainColor.textPrimary,
                )
                YappText(
                    stringResource(DesignSystemR.string.community_edit_response_body),
                    YappTypography.scaleT4Medium,
                    YappMainColor.textSecondary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AfterpartySurveyRound(startsAt)
                    AfterpartyVoteOptions(
                        selected = selected,
                        submitting = submitting,
                        onSelected = onSelected,
                        options = listOf(AfterpartyResponse.ATTENDING, AfterpartyResponse.NOT_ATTENDING),
                    )
                }
                AfterpartyVoteEditWarning()
            }
        }
        failure?.let { CommunityError(it, isRequest = true) }
        YappButton(
            text =
                stringResource(
                    if (submitting) {
                        DesignSystemR.string.community_sending
                    } else {
                        DesignSystemR.string.community_edit_response
                    },
                ),
            onClick = onSubmit,
            enabled =
                !submitting && selected != currentResponse && selected != AfterpartyResponse.UNANSWERED,
            modifier = Modifier.fillMaxWidth(),
            variant = YappButtonVariant.BrandAction,
            size = YappButtonSize.MainAction,
        )
    }
}

@Composable
internal fun AfterpartyResponseSummary(response: AfterpartyResponse) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .border(1.dp, YappMainColor.border, RoundedCornerShape(12.dp))
                .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YappText(
            stringResource(DesignSystemR.string.community_dining_label),
            YappTypography.scaleT4Regular,
            YappMainColor.textSubtle,
        )
        YappText(
            stringResource(response.label()),
            YappTypography.scaleT5Bold,
            YappMainColor.textPrimary,
        )
    }
}

@Composable
internal fun AfterpartyVoteGuidance(text: String) {
    YappText(
        text,
        YappTypography.scaleT3Regular,
        YappMainColor.textPrimary,
        modifier =
            Modifier
                .fillMaxWidth()
                .background(YappMainColor.basement, RoundedCornerShape(12.dp))
                .padding(14.dp),
    )
}

@Composable
internal fun AfterpartyVoteOptions(
    selected: AfterpartyResponse,
    submitting: Boolean,
    onSelected: (AfterpartyResponse) -> Unit,
    options: List<AfterpartyResponse> =
        listOf(AfterpartyResponse.NOT_ATTENDING, AfterpartyResponse.ATTENDING),
) {
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (option in options) {
            val isSelected = selected == option
            YappClickableSurface(
                onClick = { onSelected(option) },
                enabled = !submitting,
                color = if (isSelected) YappMainColor.brandWeakSurface else YappMainColor.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isSelected) YappMainColor.brand else YappMainColor.border),
                modifier =
                    Modifier
                        .weight(1f)
                        .semantics {
                            role = Role.RadioButton
                            this.selected = isSelected
                        },
            ) {
                Box(
                    modifier = Modifier.heightIn(min = 48.dp).padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    YappText(
                        text = stringResource(option.label()),
                        style = if (isSelected) YappTypography.scaleT4Bold else YappTypography.scaleT4Medium,
                        color = if (isSelected) YappMainColor.brand else YappMainColor.textSecondary,
                    )
                }
            }
        }
    }
}

internal fun AfterpartyResponse.label(): Int =
    when (this) {
        AfterpartyResponse.ATTENDING -> DesignSystemR.string.community_attending
        AfterpartyResponse.NOT_ATTENDING -> DesignSystemR.string.community_absent
        AfterpartyResponse.UNANSWERED -> DesignSystemR.string.community_unanswered
    }

@Composable
internal fun AfterpartySurveyRound(startsAt: java.time.Instant) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        YappText(
            stringResource(DesignSystemR.string.community_dining_label),
            YappTypography.scaleT4Bold,
            YappMainColor.textPrimary,
        )
        YappText(
            startsAt
                .atZone(SEOUL_ZONE)
                .format(
                    java.time.format.DateTimeFormatter
                        .ofPattern("HH:mm"),
                ),
            YappTypography.scaleT3Medium,
            YappMainColor.textSubtle,
        )
    }
}

@Composable
internal fun AfterpartyVoteEditWarning() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .background(YappMainColor.basement, RoundedCornerShape(10.dp))
                .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_afterparty_vote_info),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text =
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(stringResource(DesignSystemR.string.community_edit_warning_title))
                    }
                    append("  ")
                    append(stringResource(DesignSystemR.string.community_edit_warning_body))
                },
            style = YappTypography.scaleT4Regular,
            color = YappMainColor.textPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}
