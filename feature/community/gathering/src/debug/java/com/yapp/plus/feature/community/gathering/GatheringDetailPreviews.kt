package com.yapp.plus.feature.community.gathering

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.gathering.model.GatheringWeek

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringParticipantsPreview() {
    YappTheme {
        GatheringDetailScreen(
            GatheringDetailState(participants = previewParticipants),
            false,
            {},
            {},
            {},
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringMemberPreview() {
    YappTheme { GatheringParticipantRow(previewMember) }
}

private val previewWeeks = (1..6).map { GatheringWeek(it, isCompleted = it != 2 && it != 6) }

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringWeeksPreview() {
    YappTheme { GatheringWeeks(previewWeeks, canWrite = true) }
}

@Preview(showBackground = true)
@Composable
internal fun GatheringWeekStampPreview() {
    YappTheme { GatheringWeekStamp(GatheringWeek(6, false), isCurrent = true) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringWeekHeaderPreview() {
    YappTheme { GatheringWeekHeader(6) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringActivityPreview() {
    YappTheme {
        GatheringDetailScreen(
            GatheringDetailState(
                participants = previewParticipants,
                weeks = previewWeeks,
                activity =
                    GatheringPageState(
                        items = listOf(previewPost, previewPost.copy(id = 8, week = 5)),
                        isLoaded = true,
                    ),
                canWrite = true,
            ),
            true,
            {},
            {},
            {},
            {},
            {},
            {},
            {},
        )
    }
}
