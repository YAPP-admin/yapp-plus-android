package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Preview(showBackground = true, widthDp = 393, heightDp = 593)
@Composable
internal fun GatheringMixedListPreview() {
    YappTheme {
        GatheringMixedListScreen(
            filter = GatheringFilter.ALL,
            page = GatheringPageState(LocalContext.current.mixedListPreviewItems(), isLoaded = true),
            onFilter = {},
            onRefresh = {},
            onRetry = {},
            onMore = {},
            onOpen = {},
            onCreate = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 593)
@Composable
internal fun GatheringFlashListPreview() {
    YappTheme {
        GatheringMixedListScreen(
            filter = GatheringFilter.FLASH,
            page = GatheringPageState(LocalContext.current.flashPreviewItems(), isLoaded = true),
            onFilter = {},
            onRefresh = {},
            onRetry = {},
            onMore = {},
            onOpen = {},
            onCreate = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringMixedListFiltersPreview() {
    YappTheme {
        Column {
            for (filter in GatheringFilter.entries) GatheringMixedListFilters(filter, {})
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringListItemCardPreview() {
    YappTheme {
        Column {
            for (item in LocalContext.current.mixedListPreviewItems()) {
                GatheringListItemCard(item, GatheringFilter.ALL, {})
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun GatheringListItemBadgePreview() {
    YappTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (item in LocalContext.current.flashPreviewItems()) {
                GatheringListItemBadge(item, GatheringFilter.FLASH)
            }
            for (item in LocalContext.current.mixedListPreviewItems().take(2)) {
                GatheringListItemBadge(item, GatheringFilter.ALL)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 275)
@Composable
internal fun GatheringListItemBodyPreview() {
    YappTheme {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            GatheringListItemBody(
                title = stringResource(DesignSystemR.string.gathering_preview_long_title),
                description = stringResource(DesignSystemR.string.gathering_preview_study_body),
                date = stringResource(DesignSystemR.string.gathering_time_undecided),
                participantCount = 31,
                capacity = null,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringMixedListFeedbackPreview() {
    YappTheme {
        Column {
            GatheringMixedListFeedback(GatheringPageState(isLoaded = true), onRetry = {})
            GatheringMixedListFeedback(GatheringPageState(isLoading = true), onRetry = {})
            GatheringMixedListFeedback(
                GatheringPageState(failure = GatheringFailure.Unavailable),
                onRetry = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun GatheringCreateButtonPreview() {
    YappTheme { GatheringCreateButton({}) }
}
