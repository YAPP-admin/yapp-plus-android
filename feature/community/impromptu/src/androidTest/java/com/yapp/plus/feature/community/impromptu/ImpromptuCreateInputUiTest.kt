package com.yapp.plus.feature.community.impromptu

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.SavedStateHandle
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import com.yapp.plus.core.designsystem.R as DSR

@RunWith(AndroidJUnit4::class)
class ImpromptuCreateInputUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun actualFormLaunchesPhotoAndNativeDateTimePickersWithoutSubmitting() {
        val context = compose.activity
        val photo = requireNotNull(context.impromptuCreatePreviewState().photoUri)
        val owner =
            object : ActivityResultRegistryOwner {
                override val activityResultRegistry =
                    object : ActivityResultRegistry() {
                        override fun <I, O> onLaunch(
                            requestCode: Int,
                            contract: ActivityResultContract<I, O>,
                            input: I,
                            options: ActivityOptionsCompat?,
                        ) {
                            dispatchResult(requestCode, Activity.RESULT_OK, Intent().setData(Uri.parse(photo)))
                        }
                    }
            }
        lateinit var vm: ImpromptuCreateViewModel
        compose.runOnUiThread {
            vm =
                ImpromptuCreateViewModel(
                    SavedStateHandle(),
                    ImpromptuDetailReadTestRepository(context),
                    ImpromptuPhotoReader {
                        assertEquals(photo, it)
                        YappResult.Success(ImpromptuLocalPhoto(PhotoMimeType.PNG, byteArrayOf(1)))
                    },
                )
        }
        compose.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                YappTheme { ImpromptuCreateContent(vm, onBack = {}, onCreated = {}) }
            }
        }
        picker(DSR.string.impromptu_pick_photo).performScrollTo().performClick()
        compose.waitUntil(5_000) { vm.uiState.value.form.photoUri == photo }
        picker(DSR.string.impromptu_remove_photo).assertIsDisplayed()
        for (target in ImpromptuCreateEvent.Picker.entries.filter { it != ImpromptuCreateEvent.Picker.Photo }) {
            picker(target.description).performScrollTo().performClick()
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
            compose.waitForIdle()
        }
        val form = vm.uiState.value.form
        assertTrue(form.startsDate != null && form.startsTime != null)
        assertTrue(form.deadlineDate != null && form.deadlineTime != null)
        compose.onNodeWithText(context.getString(DSR.string.impromptu_time_later)).performScrollTo().performClick()
        picker(DSR.string.impromptu_pick_start_time).assertIsNotEnabled()
        compose
            .onNode(
                hasText(context.getString(DSR.string.impromptu_create)) and hasClickAction(),
            ).assertIsNotEnabled()
        val file = File(context.getExternalFilesDir(null), "impromptu-create-input.png")
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        picker(DSR.string.impromptu_remove_photo).performScrollTo().performClick()
        assertNull(vm.uiState.value.form.photoUri)
    }

    private fun picker(id: Int) = compose.onNodeWithContentDescription(compose.activity.getString(id))
}
