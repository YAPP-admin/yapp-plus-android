package com.yapp.plus.feature.community.gathering

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringListItem
import com.yapp.plus.domain.gathering.model.GatheringListKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import com.yapp.plus.core.designsystem.R as DesignSystemR

@RunWith(AndroidJUnit4::class)
class GatheringMixedListUiTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun sameIdAcrossTypesKeepsOrderAndDistinctClickTargets() {
        val items = context.mixedListPreviewItems()
        val opened = mutableListOf<GatheringListKey>()
        show(onOpen = { opened += it })
        val first = compose.onNodeWithText(text(DesignSystemR.string.gathering_preview_dinner_title))
        val second = compose.onNodeWithText(text(DesignSystemR.string.gathering_preview_study_title))
        assertTrue(first.fetchSemanticsNode().boundsInRoot.top < second.fetchSemanticsNode().boundsInRoot.top)
        first.performClick()
        second.performClick()
        compose.runOnIdle { assertEquals(listOf(items[0].key, items[1].key), opened) }
        compose.onNodeWithText("03.25 (수) 21:00").assertIsDisplayed()
        saveProof("all")
    }

    @Test fun flashPreservesStatusCountsAndTimeAndDelegatesActions() {
        val items = context.flashPreviewItems().toMutableList()
        items[0] = items[0].copy(participantCount = 31, capacity = 2)
        val filters = mutableListOf<GatheringFilter>()
        var creates = 0
        show(
            filter = GatheringFilter.FLASH,
            page = { GatheringPageState(items, isLoaded = true) },
            onFilter = { filters += it },
            onCreate = { creates++ },
        )
        compose
            .onNodeWithText(text(DesignSystemR.string.gathering_members_count, 31, 2))
            .assertIsDisplayed()
        compose
            .onNodeWithText(text(DesignSystemR.string.gathering_recruitment_closed))
            .assertIsDisplayed()
        compose.onNodeWithText(text(DesignSystemR.string.gathering_time_undecided)).assertIsDisplayed()
        compose.onNodeWithText("03.21 (토) 18:30").assertIsDisplayed()
        saveProof("flash")
        compose.onNodeWithText(text(DesignSystemR.string.gathering_all)).performClick()
        compose.onNodeWithText(text(DesignSystemR.string.gathering_flash)).assertIsSelected()
        compose.onNodeWithText(text(DesignSystemR.string.gathering_create)).performClick()
        compose.runOnIdle {
            assertEquals(listOf(GatheringFilter.ALL), filters)
            assertEquals(1, creates)
        }
    }

    @Test fun failedPageKeepsCardsAndOnlyRetriesOnInput() {
        var retries = 0
        var more = 0
        show(
            page = {
                GatheringPageState(
                    context.mixedListPreviewItems().take(1),
                    nextCursor = "retry-cursor",
                    isLoaded = true,
                    failure = GatheringFailure.Unavailable,
                )
            },
            onRetry = { retries++ },
            onMore = { more++ },
        )
        compose
            .onNodeWithText(text(DesignSystemR.string.gathering_preview_dinner_title))
            .assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, more) }
        compose.onNodeWithText(text(DesignSystemR.string.gathering_retry)).performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun loadingDoesNotShowEmptyUntilRequestCompletes() {
        val page = mutableStateOf(GatheringPageState<GatheringListItem>(isLoading = true))
        show(page = { page.value })
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        compose.onNodeWithText(text(DesignSystemR.string.gathering_empty)).assertDoesNotExist()
        compose.runOnIdle {
            page.value =
                GatheringPageState(
                    context.mixedListPreviewItems().take(1),
                    isLoading = true,
                    isLoaded = true,
                )
        }
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        compose.runOnIdle { page.value = GatheringPageState(isLoaded = true) }
        compose.onNodeWithText(text(DesignSystemR.string.gathering_empty)).assertIsDisplayed()
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertDoesNotExist()
    }

    @Test fun largeTextKeepsNullableCapacityAndLongTitleVisible() {
        val item =
            (context.mixedListPreviewItems()[1] as GatheringCard).copy(
                title = text(DesignSystemR.string.gathering_preview_long_title),
                participantCount = 31,
                capacity = null,
            )
        show(page = { GatheringPageState(listOf(item), isLoaded = true) }, fontScale = 1.5f)
        compose.onNodeWithText(item.title).assertIsDisplayed()
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithText(item.title, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        assertTrue(!layout.hasVisualOverflow || layout.isLineEllipsized(layout.lineCount - 1))
        compose
            .onNodeWithText(text(DesignSystemR.string.gathering_participant_count, 31))
            .assertIsDisplayed()
        saveProof("large-font")
    }

    private fun show(
        filter: GatheringFilter = GatheringFilter.ALL,
        page: () -> GatheringPageState<GatheringListItem> = {
            GatheringPageState(context.mixedListPreviewItems(), isLoaded = true)
        },
        onFilter: (GatheringFilter) -> Unit = {},
        onRefresh: () -> Unit = {},
        onRetry: () -> Unit = {},
        onMore: () -> Unit = {},
        onOpen: (GatheringListKey) -> Unit = {},
        onCreate: () -> Unit = {},
        fontScale: Float = 1f,
    ) {
        compose.setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density) {
                YappTheme {
                    Box(Modifier.size(width = 393.dp, height = 593.dp).testTag("mixed-list-proof")) {
                        GatheringMixedListScreen(
                            filter = filter,
                            page = page(),
                            onFilter = onFilter,
                            onRefresh = onRefresh,
                            onRetry = onRetry,
                            onMore = onMore,
                            onOpen = onOpen,
                            onCreate = onCreate,
                        )
                    }
                }
            }
        }
    }

    private fun text(
        id: Int,
        vararg args: Any,
    ) = context.getString(id, *args)

    private fun saveProof(name: String) {
        val file = File(context.getExternalFilesDir(null), "mixed-list-ui/$name.png")
        file.parentFile?.mkdirs()
        val bitmap = compose.onNodeWithTag("mixed-list-proof").captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
