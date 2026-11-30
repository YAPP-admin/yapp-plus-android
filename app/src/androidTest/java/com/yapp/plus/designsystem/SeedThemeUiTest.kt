package com.yapp.plus.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SeedThemeUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun materialButtonUsesYappBrandWithoutExplicitColorOverrides() {
        composeRule.setContent {
            YappTheme(darkTheme = false) {
                Button({}, modifier = Modifier.width(160.dp)) { Text("테마 확인") }
            }
        }
        val bitmap = composeRule.onNodeWithText("테마 확인").captureToImage().asAndroidBitmap()
        assertEquals(0xFFFF6600.toInt(), bitmap.getPixel(bitmap.width / 8, bitmap.height / 2))
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        File(context.getExternalFilesDir(null), "seed-theme.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
