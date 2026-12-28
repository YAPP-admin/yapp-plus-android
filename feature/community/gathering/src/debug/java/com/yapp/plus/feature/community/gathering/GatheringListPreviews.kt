package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringListPreview() {
    YappTheme {
        GatheringListScreen(
            GatheringListState(
                page =
                    GatheringPageState(
                        items = listOf(previewCard),
                        isLoaded = true,
                    ),
            ),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringCardPreview() {
    YappTheme { GatheringCardRow(previewCard, {}) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringMemberCountPreview() {
    YappTheme {
        Column {
            GatheringMemberCount(participantCount = 4, capacity = 5)
            GatheringMemberCount(participantCount = 4, capacity = null)
        }
    }
}
