package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
class ImpromptuDetailReadUiTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun routeShowsDetailFailureRetriesAndDelegatesBack() {
        val repo = ImpromptuDetailReadTestRepository(context).apply { failDetail = true }
        lateinit var model: ImpromptuDetailViewModel
        var back = 0
        compose.runOnUiThread { model = ImpromptuDetailViewModel(SavedStateHandle(mapOf("id" to 1L)), repo, repo) }
        compose.setContent { YappTheme { ImpromptuDetailContent(model, onBack = { back++ }) } }
        compose.onNodeWithText(text(DSR.string.gathering_error)).assertIsDisplayed()
        saveProof("detail-error")
        compose.runOnIdle { repo.failDetail = false }
        compose.onNodeWithText(text(DSR.string.gathering_retry)).performClick()
        compose.onNodeWithText(text(DSR.string.impromptu_preview_title)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_join)).assertIsDisplayed()
        saveProof("detail-content")
        compose.onNodeWithContentDescription(text(DSR.string.gathering_back)).performClick()
        compose.runOnIdle {
            assertEquals(2, repo.detailCalls)
            assertEquals(1, back)
        }
    }

    @Test fun routeRetriesMemberFailureWithoutReloadingDetail() {
        val repo = ImpromptuDetailReadTestRepository(context).apply { failMembers = true }
        lateinit var model: ImpromptuDetailViewModel
        compose.runOnUiThread { model = ImpromptuDetailViewModel(SavedStateHandle(mapOf("id" to 1L)), repo, repo) }
        compose.setContent { YappTheme { ImpromptuDetailContent(model, onBack = {}) } }
        compose.onNodeWithText(text(DSR.string.impromptu_preview_title)).assertIsDisplayed()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(text(DSR.string.gathering_retry)))
        compose.onNodeWithText(text(DSR.string.gathering_retry)).assertIsDisplayed()
        saveProof("members-error")
        compose.runOnIdle { repo.failMembers = false }
        compose.onNodeWithText(text(DSR.string.gathering_retry)).performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(text(DSR.string.impromptu_preview_host)))
        compose.onNodeWithText(text(DSR.string.impromptu_preview_host)).assertIsDisplayed()
        saveProof("members-content")
        compose.runOnIdle {
            assertEquals(1, repo.detailCalls)
            assertEquals(2, repo.memberCalls)
        }
    }

    private fun text(id: Int) = context.getString(id)

    private fun saveProof(name: String) {
        val file = File(context.getExternalFilesDir(null), "impromptu-detail-read/$name.png")
        file.parentFile?.mkdirs()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
