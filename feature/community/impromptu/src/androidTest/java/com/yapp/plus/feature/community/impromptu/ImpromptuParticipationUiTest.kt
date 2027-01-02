package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.components.toast.YappToastData
import com.yapp.plus.core.designsystem.components.toast.YappToastHost
import com.yapp.plus.core.designsystem.components.toast.YappToastManager
import com.yapp.plus.core.designsystem.components.toast.YappToastVariant
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.community.impromptu.components.ImpromptuParticipationDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import com.yapp.plus.core.designsystem.R as DSR

@RunWith(AndroidJUnit4::class)
class ImpromptuParticipationUiTest {
    @get:Rule val compose = createComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    @Test fun dialogConfirmAndDismissReportTheSelectedAction() {
        val action = mutableStateOf<ImpromptuDetailAction?>(ImpromptuDetailAction.Join)
        val confirmed = mutableListOf<ImpromptuDetailAction>()
        var dismissed = 0
        compose.setContent {
            YappTheme {
                action.value?.let { selected ->
                    ImpromptuParticipationDialog(
                        action = selected,
                        onConfirm = {
                            confirmed += selected
                            action.value = null
                        },
                        onDismiss = {
                            dismissed++
                            action.value = null
                        },
                    )
                }
            }
        }
        compose.onNodeWithText(text(DSR.string.impromptu_join_confirm)).assertIsDisplayed()
        saveProof("join-confirm")
        compose.onNodeWithText(text(DSR.string.gathering_cancel)).performClick()
        compose.runOnIdle {
            assertEquals(1, dismissed)
            assertTrue(confirmed.isEmpty())
            action.value = ImpromptuDetailAction.Join
        }
        compose.onNodeWithText(text(DSR.string.impromptu_join)).performClick()
        compose.runOnIdle { action.value = ImpromptuDetailAction.Cancel }
        compose.onNodeWithText(text(DSR.string.impromptu_cancel_confirm)).assertIsDisplayed()
        compose.onNodeWithText(text(DSR.string.impromptu_cancel_description)).assertIsDisplayed()
        saveProof("cancel-confirm")
        compose.onNodeWithText(text(DSR.string.impromptu_cancel_action)).performClick()
        compose.runOnIdle {
            assertEquals(listOf(ImpromptuDetailAction.Join, ImpromptuDetailAction.Cancel), confirmed)
        }
    }

    @Test fun snackbarCanBeDismissedAndExpires() {
        val manager = YappToastManager()
        val first = text(DSR.string.impromptu_joined)
        val second = text(DSR.string.impromptu_cancelled)
        val action = text(DSR.string.community_confirm)
        compose.setContent {
            YappTheme {
                YappToastHost(
                    toastManager = manager,
                    variant = YappToastVariant.Snackbar,
                    actionText = action,
                )
            }
        }
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { manager.tryShow(YappToastData(first, showIcon = false, durationMillis = 10_000)) }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText(first).assertIsDisplayed()
        saveProof("snackbar", compose.onRoot().captureToImage().asAndroidBitmap())
        compose.onNodeWithText(action).performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText(first).assertDoesNotExist()
        compose.runOnIdle { manager.tryShow(YappToastData(second, showIcon = false, durationMillis = 2_000)) }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText(second).assertIsDisplayed()
        compose.mainClock.advanceTimeBy(3_000)
        compose.onNodeWithText(second).assertDoesNotExist()
    }

    private fun text(id: Int) = context.getString(id)

    private fun saveProof(
        name: String,
        bitmap: Bitmap = instrumentation.uiAutomation.takeScreenshot(),
    ) {
        val file = File(context.getExternalFilesDir(null), "impromptu-ui-support/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
