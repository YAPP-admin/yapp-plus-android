package com.yapp.plus.feature.home.team.verification.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheet
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheetVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.home.attendance.components.HomeCompletionGraphic
import com.yapp.plus.feature.home.team.verification.R
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState.Approved
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState.ConfirmedAbsent
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState.Rejected
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState.UploadFailed
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun HomeTeamPhotoResultSheet(
    state: HomeTeamPhotoResultSheetState,
    onConfirm: () -> Unit,
    onRetry: () -> Unit = {},
    onContactStaff: () -> Unit = {},
    onDismiss: () -> Unit = onConfirm,
    onShown: (() -> Unit)? = null,
) {
    val title =
        when (state) {
            Approved -> DesignSystemR.string.home_team_result_approved_title
            is Rejected -> DesignSystemR.string.home_team_result_rejected_title
            is ConfirmedAbsent -> DesignSystemR.string.home_team_result_absent_title
            UploadFailed -> DesignSystemR.string.home_team_result_upload_failed_title
        }
    val description =
        when (state) {
            Approved -> stringResource(DesignSystemR.string.home_team_result_approved_description)
            is Rejected ->
                state.retryDeadlineLabel?.takeIf { it.isNotBlank() }?.let {
                    stringResource(DesignSystemR.string.home_team_result_rejected_deadline, it)
                } ?: state.blockedDescription
                    ?: stringResource(DesignSystemR.string.home_team_result_rejected_description)
                        .takeIf { state.canRetry }
            is ConfirmedAbsent -> stringResource(DesignSystemR.string.home_team_result_absent_description)
            UploadFailed -> stringResource(DesignSystemR.string.home_team_result_upload_failed_description)
        }
    val reason =
        when (state) {
            is Rejected -> state.reason
            is ConfirmedAbsent -> state.reason
            else -> null
        }
    val canRetry = state == UploadFailed || (state is Rejected && state.canRetry)
    val showContact = state is ConfirmedAbsent || state is Rejected && state.showStaffContact
    YappBottomSheet(
        onDismissRequest = onDismiss,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        showHandle = true,
        title = null,
        body = null,
        confirmText = null,
        dismissText = null,
        showActions = false,
        variant = YappBottomSheetVariant.Home,
        onShown = onShown,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                YappText(
                    text = stringResource(title),
                    style = YappTypography.scaleT7Bold,
                    color = YappHomeColor.text,
                    modifier = Modifier.semantics { heading() },
                )
                description?.let {
                    YappText(it, YappTypography.scaleT4Medium, YappHomeColor.muted)
                }
            }
            when {
                state == Approved -> HomeCompletionGraphic(Modifier.widthIn(max = 315.dp))
                state == UploadFailed ->
                    HomeTeamPhotoResultNotice(stringResource(DesignSystemR.string.home_team_result_size_notice))
                !reason.isNullOrBlank() ->
                    HomeTeamPhotoResultNotice(
                        stringResource(DesignSystemR.string.home_team_result_reason, reason),
                    )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (showContact) {
                    YappButton(
                        text = stringResource(DesignSystemR.string.home_team_result_contact_staff),
                        onClick = onContactStaff,
                        modifier = Modifier.fillMaxWidth(),
                        variant = YappButtonVariant.SolidNeutralWeak,
                        size = YappButtonSize.MainAction,
                    )
                }
                YappButton(
                    text =
                        stringResource(
                            if (canRetry) {
                                DesignSystemR.string.home_team_result_retry
                            } else {
                                DesignSystemR.string.home_confirm
                            },
                        ),
                    onClick = if (canRetry) onRetry else onConfirm,
                    modifier = Modifier.fillMaxWidth(),
                    variant = YappButtonVariant.SolidBrand,
                    size = YappButtonSize.MainAction,
                )
            }
        }
    }
}

@Composable
internal fun HomeTeamPhotoResultNotice(text: String) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(YappMainColor.criticalWeak, RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_home_team_result_notice),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )
        YappText(text, YappTypography.scaleT4Medium, YappMainColor.critical)
    }
}
