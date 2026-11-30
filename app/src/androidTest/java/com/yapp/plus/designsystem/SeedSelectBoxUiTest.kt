package com.yapp.plus.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yapp.plus.core.designsystem.components.input.YappSelectBox
import com.yapp.plus.core.designsystem.theme.YappTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedSelectBoxUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pressingChangesSurfaceAndCommitsSelectionOnlyAfterRelease() {
        var selected by mutableStateOf(false)
        composeRule.setContent {
            YappTheme(darkTheme = false) {
                YappSelectBox("항목", selected, { selected = !selected })
            }
        }
        val node = composeRule.onNodeWithText("항목")
        node.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(100)
        val bitmap = node.captureToImage().asAndroidBitmap()
        assertEquals(0xFFF8F8F8.toInt(), bitmap.getPixel(bitmap.width / 2, bitmap.height / 2))
        composeRule.runOnIdle { assertFalse(selected) }
        node.performTouchInput { up() }
        node.assertIsOn()
    }

    @Test
    fun checkmarkUsesToggleSemanticsAndDisabledOptionDoesNotChange() {
        var selected by mutableStateOf(false)
        var disabledClicked = false
        composeRule.setContent {
            YappTheme(darkTheme = false) {
                Column {
                    YappSelectBox("선택", selected, { selected = !selected })
                    YappSelectBox("비활성", false, { disabledClicked = true }, enabled = false)
                }
            }
        }
        composeRule
            .onNodeWithText("선택")
            .assertIsOff()
            .performClick()
            .assertIsOn()
        composeRule.onNodeWithText("선택").performClick().assertIsOff()
        composeRule
            .onNodeWithText("비활성")
            .assertIsNotEnabled()
            .performTouchInput { click() }
        composeRule.runOnIdle { assertFalse(disabledClicked) }
    }
}
