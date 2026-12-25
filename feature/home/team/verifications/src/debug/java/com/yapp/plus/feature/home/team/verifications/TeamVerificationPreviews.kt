package com.yapp.plus.feature.home.team.verifications

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.banner.YappActionBanner
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.ui.components.verification.VerificationAvatar
import com.yapp.plus.core.ui.components.verification.VerificationPhoto
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationProgress
import com.yapp.plus.domain.attendance.model.TeamVerificationSession
import com.yapp.plus.domain.attendance.model.TeamVerificationStatus
import com.yapp.plus.domain.attendance.model.TeamVerificationThumbnail
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.feature.home.team.verifications.components.VerificationStatus
import com.yapp.plus.feature.home.team.verifications.components.VerificationWeekSection
import com.yapp.plus.feature.home.team.verifications.model.TeamVerificationListUiState
import java.time.Instant

private val progress =
    TeamVerificationProgress(
        7L,
        "7주차 팀 세션",
        3,
        6,
        listOf(
            TeamVerificationStatus(1, "Web 1팀", true, UserPosition.PM),
            TeamVerificationStatus(2, "Web 2팀", true, UserPosition.WEB),
            TeamVerificationStatus(3, "Web 3팀", false, null),
            TeamVerificationStatus(4, "Web 4팀", true, UserPosition.PM),
            TeamVerificationStatus(5, "App 1팀", false, null),
            TeamVerificationStatus(6, "App 2팀", false, null),
        ),
    )

private val previewImage = TeamAttendancePhotoImage("https://example.test/photo", Instant.now().plusSeconds(300))

private val session =
    TeamVerificationSession(
        7,
        "7주차 팀 세션",
        listOf(
            TeamVerificationThumbnail(1, 4, "Web 4팀", previewImage),
            TeamVerificationThumbnail(2, 1, "Web 1팀", previewImage),
            TeamVerificationThumbnail(3, 2, "Web 2팀", previewImage),
        ),
    )

@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun ListPreview() =
    YappTheme {
        TeamVerificationListScreen(
            AttendanceUiState.Content(TeamVerificationListUiState(progress, listOf(session))),
            {},
            { _, _, _ -> },
            {},
        )
    }

@Preview(widthDp = 393)
@Composable
private fun StatusPreview() = YappTheme { VerificationStatus(progress) }

@Preview(widthDp = 393)
@Composable
private fun WeekPreview() = YappTheme { VerificationWeekSection(session, {}) }

@Preview
@Composable
private fun AvatarPreview() = YappTheme { VerificationAvatar(UserPosition.PM, 40.dp, false, true) }

@Preview
@Composable
private fun BlankAvatarPreview() = YappTheme { VerificationAvatar(null, 40.dp, true) }

@Preview
@Composable
private fun PhotoPreview() =
    YappTheme {
        Box(Modifier.size(130.dp)) { VerificationPhoto(null, Modifier.matchParentSize()) }
    }

@Preview(widthDp = 361)
@Composable
private fun BannerPreview() =
    YappTheme {
        YappActionBanner("이번 주 팀별 인증 모아보기", "확인하기", {})
    }
