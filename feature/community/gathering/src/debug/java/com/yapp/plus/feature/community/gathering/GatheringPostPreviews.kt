package com.yapp.plus.feature.community.gathering

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringCommentPreview() {
    YappTheme { GatheringCommentRow(previewComment) }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
internal fun GatheringPostPreview() {
    YappTheme {
        GatheringPostScreen(
            GatheringPostState(
                post = previewPost,
                userId = 3,
                canWrite = true,
                comments =
                    GatheringPageState(
                        items = listOf(previewComment),
                        isLoaded = true,
                    ),
            ),
            {},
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
internal fun GatheringPhotoViewerPreview() {
    YappTheme { GatheringPhotoViewer(listOf("https://example.test/photo"), 0, false, {}, {}, {}) }
}
