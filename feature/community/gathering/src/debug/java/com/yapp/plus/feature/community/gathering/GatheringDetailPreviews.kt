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

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringWeeksPreview() {
    YappTheme {
        GatheringWeeks(
            listOf(
                GatheringWeek(
                    1,
                    true,
                ),
                GatheringWeek(
                    2,
                    false,
                ),
                GatheringWeek(
                    3,
                    true,
                ),
            ),
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringActivityPreview() {
    YappTheme {
        GatheringDetailScreen(
            GatheringDetailState(
                participants = previewParticipants,
                weeks =
                    listOf(
                        GatheringWeek(
                            6,
                            true,
                        ),
                    ),
                activity =
                    GatheringPageState(
                        items = listOf(previewPost),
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
