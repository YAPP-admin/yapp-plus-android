package com.yapp.plus.feature.community.gathering

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringComment
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringParticipant
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.profile.model.UserPosition

internal val previewCard =
    GatheringCard(
        1,
        "iOS 아키텍처 소모임",
        "TCA로 사이드 프로젝트 리팩터링",
        null,
        "2026-12-21T12:00:00Z",
        false,
        4,
        5,
    )
internal val previewMember = GatheringParticipant("정야뿌", true, 33, UserPosition.MOBILE)
internal val previewPost =
    GatheringPost(
        7,
        6,
        "2026-12-21T13:40:00Z",
        3,
        "최야뿌",
        null,
        "각자 리팩터링한 코드 리뷰했어요.",
        emptyList(),
        3,
        4,
        3,
        false,
    )
internal val previewComment =
    GatheringComment(
        1,
        3,
        "정야뿌",
        null,
        "오늘 코드 리뷰 도움 됐어요!",
        "2026-12-21T12:00:00Z",
        true,
    )
internal val previewParticipants =
    GatheringParticipants(
        1,
        previewCard.title,
        previewCard.subtitle,
        null,
        4,
        5,
        listOf(previewMember),
    )

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringFeedbackPreview() {
    YappTheme { GatheringFeedback(GatheringFailure.Unavailable, false, {}) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringPostCardPreview() {
    YappTheme { GatheringPostCard(previewPost, {}) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringAuthorPreview() {
    YappTheme { GatheringAuthor(previewPost.authorName, previewPost.createdAt, previewPost.week) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringReactionsPreview() {
    YappTheme { GatheringReactions(previewPost, true, {}, true) }
}
