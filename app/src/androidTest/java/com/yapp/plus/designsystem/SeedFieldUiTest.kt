package com.yapp.plus.designsystem

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yapp.plus.core.designsystem.components.input.YappTextArea
import com.yapp.plus.core.designsystem.theme.YappTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedFieldUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fieldShowsErrorInsteadOfHelperAndKeepsCounterBelowInput() {
        composeRule.setContent {
            YappTheme(darkTheme = false) {
                YappTextArea(
                    value = "",
                    onValueChange = {},
                    placeholder = "사유",
                    helperText = "도움말",
                    errorText = "필수 입력",
                    maxLength = 30,
                )
            }
        }
        composeRule.onNodeWithText("필수 입력").assertExists()
        composeRule.onNodeWithText("도움말").assertDoesNotExist()
        val input = composeRule.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
        val counter = composeRule.onNodeWithText("0 / 30").getUnclippedBoundsInRoot()
        assertTrue(counter.top >= input.bottom)
        val bitmap = composeRule.onNodeWithText("0 / 30").captureToImage().asAndroidBitmap()
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        assertTrue(pixels.contains(0xFFFA342C.toInt()))
    }

    @Test
    fun textareaGrowsForLargeFontsWithoutCoveringTheCounter() {
        composeRule.setContent {
            val density = LocalDensity.current
            YappTheme(darkTheme = false) {
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, fontScale = 2f),
                ) {
                    YappTextArea("", {}, "사유", maxLength = 30)
                }
            }
        }
        val input = composeRule.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
        val counter = composeRule.onNodeWithText("0 / 30").getUnclippedBoundsInRoot()
        assertTrue(input.bottom - input.top > 94.dp)
        assertTrue(counter.top >= input.bottom)
    }
}
