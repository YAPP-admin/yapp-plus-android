package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import android.graphics.Color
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
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import com.yapp.plus.core.designsystem.R as DSR

@RunWith(AndroidJUnit4::class)
class ImpromptuDetailScreenUiTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun defaultMatchesSourceGeometryAndDelegatesBackAndJoin() {
        val state = context.impromptuDetailPreviewState()
        var back = 0
        val actions = mutableListOf<ImpromptuDetailAction>()
        show(state = { state }, onBack = { back++ }, onAction = { actions += it })
        saveProof("detail-default")
        compose.onNodeWithTag(PROOF_TAG).assertHeightIsEqualTo(SCREEN_HEIGHT.dp)
        compose
            .onNodeWithText(text(DSR.string.impromptu_members))
            .assertSourceTop(318.dp)
        val members = (state.members as ImpromptuMembersState.Content).members
        compose
            .onNodeWithText(members[0].participant.name, substring = true)
            .assertSourceTop(356.dp)
            .assertHeightIsEqualTo(40.dp)
        compose
            .onNodeWithText(members[1].participant.name, substring = true)
            .assertSourceTop(408.dp)
        compose
            .onNodeWithText(text(DSR.string.impromptu_join))
            .assertHeightIsEqualTo(52.dp)
            .assertWidthIsEqualTo(353.dp)
            .assertTopPositionInRootIsEqualTo(692.dp)
            .performClick()
        compose.onNodeWithContentDescription(text(DSR.string.gathering_back)).performClick()
        compose.onNodeWithContentDescription(text(DSR.string.impromptu_manage)).assertDoesNotExist()
        assertEquals(1, back)
        assertEquals(listOf(ImpromptuDetailAction.Join), actions)
    }

    @Test fun joinedKeepsFooterPinnedAndDelegatesRawChatAndDisabledAction() {
        val state = mutableStateOf(context.impromptuJoinedPreviewState())
        val actions = mutableListOf<ImpromptuDetailAction>()
        val opened = mutableListOf<String>()
        show(
            state = { state.value },
            onAction = {
                actions += it
                state.value = state.value.copy(isActionEnabled = false)
            },
            onOpenChat = { opened += it },
        )
        val footer = compose.onNodeWithText(text(DSR.string.impromptu_cancel))
        val bounds = footer.fetchSemanticsNode().boundsInRoot
        compose.onNodeWithText(text(DSR.string.impromptu_enter)).performClick()
        saveProof("detail-joined")
        scrollToLastMember(state.value)
        assertEquals(bounds, footer.fetchSemanticsNode().boundsInRoot)
        footer.performClick().assertIsNotEnabled().performTouchInput { click() }
        assertEquals(listOf(ImpromptuDetailAction.Cancel), actions)
        assertEquals(listOf(state.value.detail.openChatUrl), opened)
    }

    @Test fun detailAndMembersRetryIndependentlyWithoutHidingLoadedDetail() {
        val state = mutableStateOf<ImpromptuDetailState>(ImpromptuDetailState.Loading)
        var detailRetries = 0
        var memberRetries = 0
        show(
            state = { state.value },
            onDetailRetry = { detailRetries++ },
            onMembersRetry = { memberRetries++ },
        )
        val progress = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)
        compose.onNode(progress).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_members)).assertDoesNotExist()
        compose.runOnIdle { state.value = ImpromptuDetailState.Error }
        compose.onNodeWithText(text(DSR.string.impromptu_join)).assertDoesNotExist()
        compose.onNodeWithText(text(DSR.string.gathering_retry)).performClick()
        val content = context.impromptuDetailPreviewState()
        compose.runOnIdle { state.value = content.copy(members = ImpromptuMembersState.Error) }
        compose.onNodeWithText(content.detail.card.title).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.gathering_retry)).performClick()
        saveProof("detail-members-error")
        compose.runOnIdle { state.value = content.copy(members = ImpromptuMembersState.Loading) }
        compose.onNodeWithText(content.detail.card.title).assertIsDisplayed()
        compose.onNode(progress).assertIsDisplayed()
        assertEquals(1, detailRetries)
        assertEquals(1, memberRetries)
    }

    @Test fun hostKeepsPhotoSlotOnFailureAndAcceptsRefreshedImageUrl() {
        val state = mutableStateOf(context.impromptuHostPreviewState())
        var photoErrors = 0
        var manage = 0
        show(state = { state.value }, onManage = { manage++ }, onPhotoError = { photoErrors++ })
        compose.onNodeWithText(text(DSR.string.gathering_time_undecided)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_join)).assertDoesNotExist()
        compose.onNodeWithText(text(DSR.string.impromptu_cancel)).assertDoesNotExist()
        compose.onNodeWithContentDescription(text(DSR.string.impromptu_manage)).performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_edit)).performClick()
        saveProof("detail-host")
        compose.runOnIdle { state.value = state.value.copy(coverUrl = "file:///missing-cover.png") }
        compose.waitUntil(5_000) { photoErrors == 1 }
        val cover = compose.onNodeWithContentDescription(text(DSR.string.impromptu_photo))
        cover
            .assertHeightIsEqualTo(180.dp)
            .assertWidthIsEqualTo(SCREEN_WIDTH.dp)
            .assertTopPositionInRootIsEqualTo(54.dp)
        saveProof("detail-cover-error")
        val image = File(context.cacheDir, "impromptu-cover.png")
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.MAGENTA)
        image.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        compose.runOnIdle { state.value = state.value.copy(coverUrl = image.toURI().toString()) }
        compose.waitUntil(5_000) {
            val rendered = cover.captureToImage().asAndroidBitmap()
            rendered.getPixel(rendered.width / 2, rendered.height / 2) == Color.MAGENTA
        }
        assertEquals(1, photoErrors)
        assertEquals(1, manage)
        image.delete()
    }

    @Test fun largeFontKeepsLongContentAndLastMemberReachableWithPinnedFooter() {
        val state = context.impromptuJoinedPreviewState()
        val title = text(DSR.string.gathering_preview_long_title)
        val content =
            state.copy(
                detail =
                    state.detail.copy(
                        card =
                            state.detail.card.copy(
                                title = title,
                                body =
                                    state.detail.card.body
                                        .repeat(3),
                            ),
                    ),
            )
        show(state = { content }, fontScale = 1.5f)
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(title).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            it(layouts)
        }
        assertFalse(layouts.single().hasVisualOverflow)
        val footer = compose.onNodeWithText(text(DSR.string.impromptu_cancel))
        val bounds = footer.fetchSemanticsNode().boundsInRoot
        saveProof("detail-large-font-top")
        scrollToLastMember(content)
        footer.assertIsDisplayed()
        assertEquals(bounds, footer.fetchSemanticsNode().boundsInRoot)
        saveProof("detail-large-font-bottom")
    }

    private fun show(
        state: () -> ImpromptuDetailState,
        fontScale: Float = 1f,
        onBack: () -> Unit = {},
        onManage: () -> Unit = {},
        onAction: (ImpromptuDetailAction) -> Unit = {},
        onOpenChat: (String) -> Unit = {},
        onDetailRetry: () -> Unit = {},
        onMembersRetry: () -> Unit = {},
        onPhotoError: () -> Unit = {},
    ) {
        compose.setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density) {
                YappTheme {
                    Box(
                        Modifier
                            .size(width = SCREEN_WIDTH.dp, height = SCREEN_HEIGHT.dp)
                            .testTag(PROOF_TAG),
                    ) {
                        ImpromptuDetailScreen(
                            state = state(),
                            onBack = onBack,
                            onManage = onManage,
                            onAction = onAction,
                            onOpenChat = onOpenChat,
                            onDetailRetry = onDetailRetry,
                            onMembersRetry = onMembersRetry,
                            onPhotoError = onPhotoError,
                        )
                    }
                }
            }
        }
    }

    private fun SemanticsNodeInteraction.assertSourceTop(expected: Dp): SemanticsNodeInteraction {
        assertEquals(expected.value, getUnclippedBoundsInRoot().top.value, 2f)
        return this
    }

    private fun text(id: Int) = context.getString(id)

    private fun scrollToLastMember(state: ImpromptuDetailState.Content) {
        val members = state.members as ImpromptuMembersState.Content
        val name =
            members.members
                .last()
                .participant.name
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(name, substring = true))
        compose.onNodeWithText(name, substring = true).assertIsDisplayed()
    }

    private fun saveProof(name: String) {
        val file = File(context.getExternalFilesDir(null), "impromptu-ui/$name.png")
        file.parentFile?.mkdirs()
        val bitmap = compose.onNodeWithTag(PROOF_TAG).captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    companion object {
        private const val PROOF_TAG = "impromptu-screen-proof"
        private const val SCREEN_WIDTH = 393
        private const val SCREEN_HEIGHT = 756
    }
}
