package com.yapp.plus.feature.home.team.verification

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.main.YappMainHeader
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.home.team.verification.components.HomeTeamPhotoPendingDetails
import com.yapp.plus.feature.home.team.verification.components.HomeTeamPhotoReceiptDetails
import com.yapp.plus.feature.home.team.verification.components.HomeTeamPhotoResultNotice
import com.yapp.plus.feature.home.team.verification.components.HomeTeamPhotoResultSheet
import com.yapp.plus.feature.home.team.verification.components.HomeTeamPhotoSessionAction
import com.yapp.plus.feature.home.team.verification.components.HomeTeamPhotoSessionCard
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoReceiptUiModel
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoResultSheetState.UploadFailed
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSessionUiState
import java.time.LocalDate
import com.yapp.plus.core.designsystem.R as DesignSystemR
import com.yapp.plus.feature.home.team.verification.R as HomeFeatureR

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoSubmittedPreview() =
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoSubmittedScreen(
            receipt = teamPhotoPreviewReceipt(),
            onBack = {},
            onConfirm = {},
            modifier = Modifier.systemBarsPadding(),
        )
    }

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoPendingPreview() = TeamPhotoHomePreview(state = teamPhotoPreviewPending())

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoApprovedPreview() =
    TeamPhotoHomePreview(
        state = HomeTeamPhotoSessionUiState.Approved,
        sheet = HomeTeamPhotoResultSheetState.Approved,
    )

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoRejectedPreview() =
    TeamPhotoHomePreview(
        sheet =
            HomeTeamPhotoResultSheetState.Rejected(
                retryDeadlineLabel = stringResource(DesignSystemR.string.home_team_result_preview_deadline),
                reason = stringResource(DesignSystemR.string.home_team_result_preview_reason),
                canRetry = true,
            ),
    )

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoNotSelectedPreview() {
    val reason = stringResource(DesignSystemR.string.home_team_result_preview_reason)
    TeamPhotoHomePreview(sheet = HomeTeamPhotoResultSheetState.ConfirmedAbsent(reason))
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoUploadFailurePreview() = TeamPhotoHomePreview(sheet = UploadFailed)

@Composable
private fun TeamPhotoHomePreview(
    state: HomeTeamPhotoSessionUiState = HomeTeamPhotoSessionUiState.AwaitingPhoto,
    sheet: HomeTeamPhotoResultSheetState? = null,
) {
    val sessionDate = LocalDate.of(2026, 11, 7)
    val backdrop = Modifier.fillMaxSize().background(YappHomeColor.background)
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column(backdrop.systemBarsPadding()) {
            YappMainHeader(
                title = stringResource(DesignSystemR.string.attendance_home_title),
                iconResource = DesignSystemR.drawable.ic_notification,
                iconDescription = stringResource(DesignSystemR.string.attendance_home_notifications),
                iconTint = YappHomeColor.subtle,
                leadingContent = {
                    Image(
                        painterResource(DesignSystemR.drawable.graphic_yapp_logo),
                        stringResource(DesignSystemR.string.attendance_home_title),
                        Modifier.size(width = 80.dp, height = 30.dp),
                    )
                },
            )
            HomeTeamPhotoSessionCard(
                state = state,
                sessionName = stringResource(DesignSystemR.string.home_team_result_preview_session_name),
                sessionTimeLabel = stringResource(DesignSystemR.string.home_team_photo_preview_time),
                weekCalendar = {},
                onUpload = {},
                onReviewResult = {},
                onViewPhoto = {},
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                thumbnail = { TeamPhotoPreviewThumbnail(it) },
            )
        }
        if (sheet != null) {
            HomeTeamPhotoResultSheet(
                state = sheet,
                onConfirm = {},
                onRetry = {},
                onContactStaff = {},
                onDismiss = {},
            )
        }
    }
}

@Composable
internal fun teamPhotoPreviewReceipt() =
    HomeTeamPhotoReceiptUiModel(
        teamName = stringResource(DesignSystemR.string.home_team_result_preview_team),
        submittedTimeLabel = stringResource(DesignSystemR.string.home_team_result_preview_time),
        uploadTimeLabel = stringResource(DesignSystemR.string.home_team_result_preview_time),
        attendeeCount = 4,
        teamMemberCount = 5,
        attendeeNamesLabel = stringResource(DesignSystemR.string.home_team_result_preview_members),
    )

@Composable
internal fun teamPhotoPreviewPending() =
    HomeTeamPhotoSessionUiState.Pending(
        uploadTimeLabel = stringResource(DesignSystemR.string.home_team_result_preview_time),
        uploaderName = stringResource(DesignSystemR.string.home_team_result_preview_uploader),
        attendeeCount = 4,
    )

@Preview(widthDp = 353, showBackground = true)
@Composable
fun TeamPhotoReceiptDetailsPreview() {
    HomeTeamPhotoReceiptDetails(teamPhotoPreviewReceipt())
}

@Preview(widthDp = 321, showBackground = true)
@Composable
fun TeamPhotoPendingDetailsPreview() {
    HomeTeamPhotoPendingDetails(
        state = teamPhotoPreviewPending(),
        thumbnail = { TeamPhotoPreviewThumbnail(it) },
        onViewPhoto = {},
    )
}

@Preview(widthDp = 337, showBackground = true)
@Composable
fun TeamPhotoResultNoticePreview() {
    HomeTeamPhotoResultNotice(stringResource(DesignSystemR.string.home_team_result_size_notice))
}

@Preview(widthDp = 353, showBackground = true)
@Composable
fun TeamPhotoSessionCardPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoSessionCard(
            state = HomeTeamPhotoSessionUiState.AwaitingPhoto,
            sessionName = stringResource(DesignSystemR.string.home_team_result_preview_session_name),
            sessionTimeLabel = stringResource(DesignSystemR.string.home_team_photo_preview_time),
            weekCalendar = {},
            onUpload = {},
            onReviewResult = {},
        )
    }
}

@Preview(widthDp = 353, showBackground = true)
@Composable
fun TeamPhotoLookupActionsPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column {
            val states =
                listOf(
                    HomeTeamPhotoSessionUiState.Loading,
                    HomeTeamPhotoSessionUiState.LookupFailed,
                    HomeTeamPhotoSessionUiState.ResultAvailable,
                )
            for (state in states) {
                HomeTeamPhotoSessionAction(
                    state = state,
                    onUpload = {},
                    onReviewResult = {},
                )
            }
        }
    }
}

@Preview(widthDp = 321, showBackground = true)
@Composable
fun TeamPhotoPendingWithoutImageOrUploaderPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoPendingDetails(
            state = teamPhotoPreviewPending().copy(uploaderName = null),
            thumbnail = null,
            onViewPhoto = null,
        )
    }
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
fun TeamPhotoRejectedAfterDeadlinePreview() =
    TeamPhotoHomePreview(
        state = HomeTeamPhotoSessionUiState.ResultAvailable,
        sheet =
            HomeTeamPhotoResultSheetState.Rejected(
                retryDeadlineLabel = null,
                reason = stringResource(DesignSystemR.string.home_team_result_preview_reason),
                canRetry = false,
                showStaffContact = true,
            ),
    )

@Composable
internal fun TeamPhotoPreviewThumbnail(modifier: Modifier) {
    Image(
        painter = painterResource(HomeFeatureR.drawable.home_team_result_thumbnail),
        contentDescription = null,
        modifier = modifier,
    )
}
