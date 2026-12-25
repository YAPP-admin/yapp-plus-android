package com.yapp.plus.navigation

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.feature.home.components.HomeReportPreview
import com.yapp.plus.feature.home.model.HomeInteractionUiState
import com.yapp.plus.feature.home.model.HomeSheet
import com.yapp.plus.feature.setting.SettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class DesignQaFixUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun reportReasonSupportsMultilineAndKeepsCounterOutsideField() {
        var state by mutableStateOf(
            HomeInteractionUiState(
                sheet = HomeSheet.ReportReason,
                reportType = AttendanceReportType.EARLY_LEAVE,
            ),
        )
        composeRule.setContent {
            Box(Modifier.requiredWidth(393.dp).background(Color.White).testTag("report")) {
                HomeReportPreview(
                    state,
                    onReasonChanged = { state = state.copy(reportReason = it) },
                )
            }
        }
        val input = composeRule.onNode(hasSetTextAction())
        val inputBounds = input.getUnclippedBoundsInRoot()
        val counterBounds = composeRule.onNodeWithText("0 / 30").getUnclippedBoundsInRoot()
        assertTrue(counterBounds.top >= inputBounds.bottom)
        composeRule.onNodeWithText("제출하기").assertIsNotEnabled()
        assertButtonColor("제출하기", 0xFFF3F4F5.toInt())
        saveReport("report-empty")

        val reason = "교통 지연으로\n지각 예정입니다"
        input.performTextReplacement(reason)
        composeRule.onNodeWithText("${reason.length} / 30").assertExists()
        composeRule.onNodeWithText("제출하기").assertIsEnabled()
        assertButtonColor("제출하기", 0xFFFF6600.toInt())
        saveReport("report-multiline")

        input.performTextReplacement(" \n ")
        composeRule.onNodeWithText("제출하기").assertIsNotEnabled()
    }

    @Test
    fun reportOptionKeepsSelectionAndConfirmActionWithCheckmark() {
        val state = HomeInteractionUiState(sheet = HomeSheet.ReportType)
        var selectedTypes by mutableStateOf(emptySet<AttendanceReportType>())
        var confirmedTypes: Set<AttendanceReportType> = emptySet()
        composeRule.setContent {
            Box(Modifier.requiredWidth(393.dp).background(Color.White).testTag("report")) {
                HomeReportPreview(
                    state,
                    onTypeSelected = { type ->
                        selectedTypes = selectedTypes + type
                    },
                    onConfirm = { confirmedTypes = selectedTypes },
                    selectedTypes = selectedTypes,
                )
            }
        }
        composeRule.onNodeWithText("다음").assertIsNotEnabled()
        composeRule.onNodeWithText("지각").performClick().assertIsOn()
        saveReport("report-checkmark")
        composeRule.onNodeWithText("조퇴").performClick().assertIsOn()
        composeRule.onNodeWithText("다음").performClick()
        composeRule.onNodeWithText("지각").assertIsOn()
        saveReport("report-multiple-types")
        composeRule.onNodeWithText("결석").assertIsOff()
        composeRule.runOnIdle {
            assertEquals(setOf(AttendanceReportType.LATE, AttendanceReportType.EARLY_LEAVE), confirmedTypes)
        }
    }

    @Test
    fun withdrawalConfirmUsesCriticalColorAndCancelDoesNotDelete() {
        var deleted = false
        composeRule.setContent {
            YappTheme(darkTheme = false, dynamicColor = false) {
                SettingsScreen({}, {}, onDeleteAccount = { deleted = true })
            }
        }
        composeRule.onNodeWithText("회원 탈퇴").performClick()
        assertButtonColor("탈퇴하기", 0xFFFA342C.toInt())
        saveDialog("withdrawal-confirm")
        composeRule.onNodeWithText("취소").performClick()
        composeRule.onNodeWithText("탈퇴하기").assertDoesNotExist()
        composeRule.runOnIdle { assertFalse(deleted) }
    }

    @Test
    fun withdrawalErrorKeepsOrdinaryDismissAction() {
        var dismissed = false
        composeRule.setContent {
            YappTheme(darkTheme = false, dynamicColor = false) {
                SettingsScreen(
                    {},
                    {},
                    hasDeleteAccountError = true,
                    onDeleteAccountErrorDismissed = { dismissed = true },
                )
            }
        }
        assertButtonColor("확인", 0xFFFF6600.toInt())
        composeRule.onNodeWithText("확인").performClick()
        composeRule.runOnIdle { assertTrue(dismissed) }
    }

    private fun assertButtonColor(
        text: String,
        expected: Int,
    ) {
        val bitmap = composeRule.onNodeWithText(text).captureToImage().asAndroidBitmap()
        assertEquals(expected, bitmap.getPixel(bitmap.width / 8, bitmap.height / 2))
    }

    private fun saveReport(name: String) {
        saveBitmap(name, composeRule.onNodeWithTag("report").captureToImage().asAndroidBitmap())
    }

    private fun saveDialog(name: String) {
        saveBitmap(name, composeRule.onNode(isDialog()).captureToImage().asAndroidBitmap())
    }

    private fun saveBitmap(
        name: String,
        bitmap: Bitmap,
    ) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val folder = File(context.getExternalFilesDir(null), "design-qa-fixes").apply { mkdirs() }
        File(folder, "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
