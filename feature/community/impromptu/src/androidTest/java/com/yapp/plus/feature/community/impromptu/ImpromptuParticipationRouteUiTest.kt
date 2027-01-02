package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import com.yapp.plus.core.designsystem.R as DSR

@RunWith(AndroidJUnit4::class)
class ImpromptuParticipationRouteUiTest {
    @get:Rule val compose = createComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    @Test fun joinAndCancelRequireConfirmationAndRefreshActualScreenState() {
        val repo = ImpromptuDetailReadTestRepository(context)
        lateinit var model: ImpromptuDetailViewModel
        compose.runOnUiThread {
            model = ImpromptuDetailViewModel(SavedStateHandle(mapOf("id" to 1L)), repo, repo)
        }
        compose.setContent { YappTheme { ImpromptuDetailContent(model, onBack = {}) } }
        compose.onNodeWithText(text(DSR.string.impromptu_join)).performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_join_confirm)).assertIsDisplayed()
        assertEquals(0, repo.joins)
        saveDialog("join-confirm")
        compose.onNodeWithText(text(DSR.string.gathering_cancel)).performClick()
        assertEquals(0, repo.joins)
        compose.onNodeWithText(text(DSR.string.impromptu_join)).performClick()
        compose
            .onNode(hasText(text(DSR.string.impromptu_join)) and hasAnyAncestor(isDialog()))
            .performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_joined)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_cancel)).assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(1, repo.joins)
            assertEquals(
                6,
                model.uiState.value.detail
                    ?.card
                    ?.participantCount,
            )
            assertTrue(
                model.uiState.value.detail
                    ?.openChatUrl
                    ?.isNotEmpty() == true,
            )
        }
        saveScreen("joined")
        compose.onNodeWithText(text(DSR.string.impromptu_cancel)).performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_cancel_description)).assertIsDisplayed()
        assertEquals(0, repo.cancellations)
        saveDialog("cancel-confirm")
        compose.onNodeWithText(text(DSR.string.impromptu_cancel_action)).performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_cancelled)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_join)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_enter)).assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(1, repo.cancellations)
            assertEquals(
                5,
                model.uiState.value.detail
                    ?.card
                    ?.participantCount,
            )
            assertEquals(3, repo.detailCalls)
            assertEquals(3, repo.memberCalls)
        }
        saveScreen("cancelled")
    }

    private fun text(id: Int) = context.getString(id)

    private fun saveDialog(name: String) {
        SystemClock.sleep(350)
        saveProof(name, instrumentation.uiAutomation.takeScreenshot())
    }

    private fun saveScreen(name: String) {
        saveProof(name, compose.onRoot().captureToImage().asAndroidBitmap())
    }

    private fun saveProof(
        name: String,
        bitmap: Bitmap,
    ) {
        val file = File(context.getExternalFilesDir(null), "impromptu-participation-route/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
