package com.yapp.plus.feature.home.team.verification.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.home.team.verification.R
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.Approved
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.AwaitingPhoto
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.BeforeStart
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.Closed
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.Loading
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.LookupFailed
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.NotEligible
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.Pending
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.ResultAvailable
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState.Reviewing
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun HomeTeamPhotoSessionCard(
    state: HomeTeamPhotoSessionUiState,
    sessionName: String,
    sessionTimeLabel: String,
    weekCalendar: @Composable () -> Unit,
    onUpload: () -> Unit,
    onReviewResult: () -> Unit,
    modifier: Modifier = Modifier,
    onViewPhoto: (() -> Unit)? = null,
    thumbnail: (@Composable (Modifier) -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = YappHomeColor.surface,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(DesignSystemR.drawable.ic_map_pin),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = YappHomeColor.placeholder,
                    )
                    val location =
                        stringResource(DesignSystemR.string.home_team_result_session_location, sessionTimeLabel)
                    YappText(location, YappTypography.scaleT3Medium, YappHomeColor.subtle)
                }
                val sessionSuffix = stringResource(DesignSystemR.string.home_session_name_suffix)
                val title =
                    stringResource(
                        DesignSystemR.string.home_team_result_session_title,
                        sessionName.trim().removeSuffix(sessionSuffix).trimEnd(),
                    )
                YappText(title, YappTypography.scaleT7Bold, YappHomeColor.text)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                weekCalendar()
                if (state is Pending) HomeTeamPhotoPendingDetails(state, thumbnail, onViewPhoto)
            }
            HomeTeamPhotoSessionAction(
                state = state,
                onUpload = onUpload,
                onReviewResult = onReviewResult,
            )
        }
    }
}

@Composable
internal fun HomeTeamPhotoSessionAction(
    state: HomeTeamPhotoSessionUiState,
    onUpload: () -> Unit,
    onReviewResult: () -> Unit,
) {
    if (state == Loading) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = YappHomeColor.brand,
            )
        }
        return
    }
    if (state == LookupFailed) {
        HomeTeamSessionError(DesignSystemR.string.home_team_result_lookup_error)
        return
    }
    val label =
        when (state) {
            AwaitingPhoto -> stringResource(DesignSystemR.string.home_team_result_upload)
            is BeforeStart -> stringResource(DesignSystemR.string.home_session_starts, state.startTimeLabel)
            Closed -> stringResource(DesignSystemR.string.attendance_status_not_open)
            NotEligible -> stringResource(DesignSystemR.string.attendance_status_not_eligible)
            Reviewing, is Pending -> stringResource(DesignSystemR.string.home_team_result_pending_action)
            Approved -> stringResource(DesignSystemR.string.home_attended)
            ResultAvailable -> stringResource(DesignSystemR.string.home_team_result_check)
            Loading, LookupFailed -> return
        }
    val action =
        when (state) {
            AwaitingPhoto -> onUpload
            ResultAvailable -> onReviewResult
            else -> null
        }
    YappButton(
        text = label,
        onClick = { action?.invoke() },
        modifier = Modifier.fillMaxWidth(),
        variant = YappButtonVariant.HomeAttendance,
        size = YappButtonSize.HomeSecondarySmall,
        enabled = action != null,
    )
}

@Composable
internal fun HomeTeamPhotoPendingDetails(
    state: Pending,
    thumbnail: (@Composable (Modifier) -> Unit)?,
    onViewPhoto: (() -> Unit)?,
) {
    val photoAction =
        onViewPhoto?.let {
            Modifier.noRippleClickable(
                onClickLabel = stringResource(DesignSystemR.string.home_team_result_view_photo),
                role = Role.Button,
                onClick = it,
            )
        } ?: Modifier
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(YappMainColor.layerFill)
                .then(photoAction)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        thumbnail?.invoke(Modifier.size(41.dp).clip(RoundedCornerShape(6.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val title = stringResource(DesignSystemR.string.home_team_result_pending_title)
            YappText(title, YappTypography.scaleT4Bold, YappHomeColor.text)
            val uploader = state.uploaderName?.takeIf { it.isNotBlank() }
            val details =
                if (uploader == null) {
                    stringResource(
                        DesignSystemR.string.home_team_result_pending_details_without_uploader,
                        state.uploadTimeLabel,
                        state.attendeeCount,
                    )
                } else {
                    stringResource(
                        DesignSystemR.string.home_team_result_pending_details,
                        state.uploadTimeLabel,
                        uploader,
                        state.attendeeCount,
                    )
                }
            YappText(
                details,
                YappTypography.scaleT2Medium,
                YappHomeColor.subtle,
            )
        }
        if (onViewPhoto != null) {
            Image(
                painter = painterResource(R.drawable.ic_home_team_result_camera),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
