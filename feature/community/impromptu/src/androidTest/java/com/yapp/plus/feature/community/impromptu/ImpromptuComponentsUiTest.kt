package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.feature.community.impromptu.components.ImpromptuDetailHeader
import com.yapp.plus.feature.community.impromptu.components.ImpromptuDetailInfo
import com.yapp.plus.feature.community.impromptu.components.ImpromptuParticipantRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@RunWith(AndroidJUnit4::class)
class ImpromptuComponentsUiTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun preservesServerCountsAndDelegatesHeaderAndChatActions() {
        val data = context.impromptuPreviewData()
        val url = text(DSR.string.impromptu_preview_chat)
        val detail =
            data.detail.copy(
                card = data.detail.card.copy(participantCount = 9, capacity = 2),
                openChatUrl = url,
            )
        val opened = mutableListOf<String>()
        var back = 0
        var manage = 0
        show {
            ImpromptuDetailHeader(canManage = true, onBack = { back++ }, onManage = { manage++ })
            ImpromptuDetailInfo(detail, { opened += it })
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.x3)) {
                for (member in data.participants) {
                    ImpromptuParticipantRow(member, generationNumber = 29)
                }
            }
        }
        compose.onNodeWithText(text(DSR.string.impromptu_count, 9, 2)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.gathering_recruiting)).assertIsDisplayed()
        compose.onNodeWithText("2026.03.21 (토) 18:30").assertIsDisplayed()
        compose.onNodeWithText("03.20 (금) 23:59").assertIsDisplayed()
        compose
            .onNodeWithText(data.participants.first().name, substring = true)
            .assertHeightIsEqualTo(40.dp)
        val description = text(DSR.string.impromptu_manage)
        val icon = compose.onNodeWithContentDescription(description, useUnmergedTree = true)
        icon.assertWidthIsEqualTo(24.dp).assertHeightIsEqualTo(24.dp)
        compose.waitUntil(5_000) {
            val bitmap = icon.captureToImage().asAndroidBitmap()
            val background = bitmap.getPixel(0, 0)
            (0 until bitmap.width).any { bitmap.getPixel(it, bitmap.height / 2) != background }
        }
        saveProof("info-members")
        compose.onNodeWithContentDescription(text(DSR.string.gathering_back)).performClick()
        compose.onNodeWithContentDescription(text(DSR.string.impromptu_manage)).performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_edit)).performClick()
        compose
            .onNodeWithText(text(DSR.string.impromptu_enter))
            .assertHeightIsEqualTo(36.dp)
            .assertWidthIsEqualTo(55.dp)
            .performClick()
        compose.runOnIdle {
            assertEquals(1, back)
            assertEquals(1, manage)
            assertEquals(listOf(url), opened)
        }
    }

    @Test fun largeTextKeepsUnknownMetadataAndHostBadgeWithoutInventingTimeOrChat() {
        val data = context.impromptuPreviewData()
        val title = text(DSR.string.gathering_preview_long_title)
        val card = data.detail.card.copy(title = title, startsTime = null, isRecruiting = false)
        val detail =
            data.detail.copy(
                card = card,
                manuallyClosedAt = Instant.parse("2026-03-19T14:30:00Z"),
                openChatUrl = " ",
            )
        val host =
            data.participants.first().copy(
                position = UserPosition.UNKNOWN,
                teamName = null,
                isMe = true,
            )
        val team = text(DSR.string.impromptu_preview_body).repeat(2)
        val me = data.participants[1].copy(teamName = team, isMe = true)
        show(fontScale = 1.5f) {
            ImpromptuDetailHeader(canManage = false, onBack = {}, onManage = {})
            ImpromptuDetailInfo(detail, {})
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.x3)) {
                ImpromptuParticipantRow(host, generationNumber = null)
                ImpromptuParticipantRow(me, generationNumber = 29)
            }
        }
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(title).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            it(layouts)
        }
        assertFalse(layouts.single().hasVisualOverflow)
        compose.onNodeWithText(text(DSR.string.gathering_time_undecided)).assertIsDisplayed()
        compose.onNodeWithText("03.19 (목) 23:30").assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.gathering_recruitment_closed)).assertIsDisplayed()
        compose
            .onAllNodesWithText(
                text(DSR.string.gathering_unknown),
                useUnmergedTree = true,
            ).assertCountEquals(2)
        compose
            .onNodeWithText(text(DSR.string.impromptu_host), useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose
            .onNodeWithText(text(DSR.string.impromptu_me), useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText(team, useUnmergedTree = true).assertDoesNotExist()
        compose
            .onNodeWithText(text(DSR.string.gathering_generation, 29), useUnmergedTree = true)
            .assertIsDisplayed()
        compose
            .onNodeWithText(text(DSR.string.profile_position_designer), useUnmergedTree = true)
            .assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_enter)).assertDoesNotExist()
        compose.onNodeWithContentDescription(text(DSR.string.impromptu_manage)).assertDoesNotExist()
        saveProof("large-font")
    }

    @Test fun createEmptyDelegatesUnmodifiedTextAndAllPickerTargets() {
        val events = mutableListOf<ImpromptuCreateEvent>()
        show {
            Box(Modifier.height(756.dp)) {
                ImpromptuCreateScreen(ImpromptuCreateState(), events::add)
            }
        }
        val camera = compose.onNodeWithContentDescription(text(DSR.string.impromptu_pick_photo))
        compose.waitUntil(5_000) {
            val b = camera.captureToImage().asAndroidBitmap()
            (b.width / 4 until b.width * 3 / 4).any {
                b.getPixel(it, b.height * 3 / 8) != Color.WHITE
            }
        }
        saveProof("create-empty-top")
        compose
            .onNode(
                hasText(text(DSR.string.impromptu_create)) and hasClickAction(),
            ).assertIsNotEnabled()
        compose.onNodeWithText(text(DSR.string.impromptu_chat_guide)).performScrollTo()
        saveProof("create-empty-bottom")
        val fields =
            mapOf(
                DSR.string.impromptu_name_hint to ImpromptuCreateEvent.Field.Title,
                DSR.string.impromptu_body to ImpromptuCreateEvent.Field.Body,
                DSR.string.impromptu_maximum_hint to ImpromptuCreateEvent.Field.Capacity,
                DSR.string.impromptu_chat_hint to ImpromptuCreateEvent.Field.OpenChat,
            )
        val raw = " " + text(DSR.string.impromptu_preview_run_chat) + " "
        for ((label, field) in fields) {
            compose
                .onNodeWithContentDescription(text(label))
                .performScrollTo()
                .performTextReplacement(raw)
            assertTrue(events.contains(ImpromptuCreateEvent.TextChanged(field, raw)))
        }
        for (picker in ImpromptuCreateEvent.Picker.entries) {
            compose
                .onNodeWithContentDescription(text(picker.description))
                .performScrollTo()
                .performClick()
            assertTrue(events.contains(ImpromptuCreateEvent.Pick(picker)))
        }
        compose
            .onNodeWithText(text(DSR.string.impromptu_time_later))
            .performScrollTo()
            .performClick()
        assertTrue(events.contains(ImpromptuCreateEvent.TimeUndecidedChanged(true)))
        compose.onNodeWithContentDescription(text(DSR.string.gathering_back)).performClick()
        assertTrue(events.contains(ImpromptuCreateEvent.Back))
    }

    @Test fun createFilledPreservesPhotoAndDeadlineWhileUndecidedOrSubmitting() {
        val state = mutableStateOf(context.impromptuCreatePreviewState())
        val scale = mutableStateOf(1f)
        val events = mutableListOf<ImpromptuCreateEvent>()
        show {
            val density = Density(LocalDensity.current.density, scale.value)
            CompositionLocalProvider(LocalDensity provides density) {
                Box(Modifier.height(756.dp)) {
                    ImpromptuCreateScreen(state.value, onEvent = {
                        events += it
                        if (it == ImpromptuCreateEvent.Submit) {
                            state.value = state.value.copy(isEditable = false)
                        }
                    })
                }
            }
        }
        val photo = compose.onNodeWithContentDescription(text(DSR.string.impromptu_photo))
        val emptyPhoto = YappMainColor.basement.toArgb()
        compose.waitUntil(5_000) {
            photo.captureToImage().asAndroidBitmap().getPixel(20, 20) != emptyPhoto
        }
        photo.assertWidthIsEqualTo(80.dp).assertHeightIsEqualTo(80.dp)
        saveProof("create-filled-top")
        compose.onNodeWithContentDescription(text(DSR.string.impromptu_remove_photo)).performClick()
        assertTrue(events.contains(ImpromptuCreateEvent.RemovePhoto))
        compose.onNodeWithText(text(DSR.string.impromptu_chat_guide)).performScrollTo()
        saveProof("create-filled-bottom")
        compose.runOnIdle { state.value = state.value.copy(isTimeUndecided = true) }
        compose
            .onNodeWithContentDescription(
                text(DSR.string.impromptu_pick_start_time),
            ).performScrollTo()
            .assertIsNotEnabled()
        compose
            .onNodeWithContentDescription(text(DSR.string.impromptu_pick_deadline_time))
            .assertIsEnabled()
        saveProof("create-time-undecided")
        compose.runOnIdle { scale.value = 1.5f }
        compose.onNodeWithContentDescription(text(DSR.string.impromptu_name_hint)).performScrollTo()
        saveProof("create-large-font-top")
        compose.onNodeWithText(text(DSR.string.impromptu_chat_guide)).performScrollTo()
        saveProof("create-large-font-bottom")
        compose
            .onNode(
                hasText(text(DSR.string.impromptu_create)) and hasClickAction(),
            ).performClick()
            .assertIsNotEnabled()
        assertEquals(1, events.count { it == ImpromptuCreateEvent.Submit })
    }

    private fun show(
        fontScale: Float = 1f,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density) {
                YappTheme {
                    Column(
                        Modifier
                            .width(393.dp)
                            .background(YappMainColor.surface)
                            .verticalScroll(rememberScrollState())
                            .testTag("impromptu-proof"),
                    ) { content() }
                }
            }
        }
    }

    private fun text(
        id: Int,
        vararg args: Any,
    ) = context.getString(id, *args)

    private fun saveProof(name: String) {
        val file = File(context.getExternalFilesDir(null), "impromptu-ui/$name.png")
        file.parentFile?.mkdirs()
        val bitmap = compose.onNodeWithTag("impromptu-proof").captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
