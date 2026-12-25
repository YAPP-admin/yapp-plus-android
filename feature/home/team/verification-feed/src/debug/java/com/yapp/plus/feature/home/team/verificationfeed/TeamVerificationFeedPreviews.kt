package com.yapp.plus.feature.home.team.verificationfeed

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.ui.components.verification.VerificationPhotoViewer
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.domain.attendance.model.TeamVerificationPost
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.feature.home.team.verificationfeed.components.VerificationPost
import java.time.Instant

private val post =
    TeamVerificationPost(
        1,
        4,
        "Web 4팀",
        "강야뿌",
        UserPosition.PM,
        "03.07 14:25",
        4,
        5,
        TeamAttendancePhotoImage("https://example.test/photo", Instant.now().plusSeconds(300)),
    )

@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun FeedPreview() =
    YappTheme {
        TeamVerificationFeedScreen(
            AttendanceUiState.Content(TeamVerificationFeed(7, "7주차 팀 세션", listOf(post))),
            "7주차 팀 세션",
            {},
            {},
        )
    }

@Preview(widthDp = 393)
@Composable
private fun PostPreview() = YappTheme { VerificationPost(post) }

@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun EmptyFeedPreview() =
    YappTheme {
        TeamVerificationFeedScreen(AttendanceUiState.Empty, "7주차 팀 세션", {}, {})
    }

@Preview(widthDp = 393, heightDp = 852)
@Composable
private fun ViewerPreview() =
    YappTheme {
        VerificationPhotoViewer(null, {}, {}, {})
    }
