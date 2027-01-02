package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent as Event

@RunWith(AndroidJUnit4::class)
class ImpromptuCreateSubmitUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun validFormSubmitsOnceAndNotifiesParentOnConfirmedCreation() {
        val context = compose.activity
        val photo = requireNotNull(context.impromptuCreatePreviewState().photoUri)
        val now = Instant.parse("2027-01-01T00:00:00Z")
        val drafts = mutableListOf<ImpromptuDraft>()
        var uploads = 0
        var callbacks = 0
        val repository =
            object : ImpromptuRepository by ImpromptuDetailReadTestRepository(context) {
                override suspend fun uploadThumbnail(
                    contentType: String,
                    bytes: ByteArray,
                ): YappResult.Success<ImpromptuUploadedPhoto> {
                    assertEquals(PhotoMimeType.PNG, contentType)
                    assertTrue(bytes.contentEquals(byteArrayOf(1, 2, 3)))
                    uploads++
                    return YappResult.Success(ImpromptuUploadedPhoto("photo-ref", now.plusSeconds(3600)))
                }

                override suspend fun createImpromptu(draft: ImpromptuDraft): YappResult.Success<Long> {
                    drafts += draft
                    return YappResult.Success(9)
                }
            }
        lateinit var vm: ImpromptuCreateViewModel
        compose.runOnUiThread {
            vm =
                ImpromptuCreateViewModel(
                    SavedStateHandle(),
                    repository,
                    ImpromptuPhotoReader {
                        assertEquals(photo, it)
                        YappResult.Success(ImpromptuLocalPhoto(PhotoMimeType.PNG, byteArrayOf(1, 2, 3)))
                    },
                    Clock.fixed(now, ZoneOffset.UTC),
                )
            vm.onEvent(Event.TextChanged(Event.Field.Title, "테스트 번개"))
            vm.onEvent(Event.TextChanged(Event.Field.Body, "테스트 본문"))
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "3"))
            vm.onEvent(Event.TextChanged(Event.Field.OpenChat, " open.kakao.com/o/test "))
            vm.onEvent(Event.Pick(Event.Picker.StartsDate))
            vm.selectDate(Event.Picker.StartsDate, LocalDate.of(2027, 1, 2))
            vm.onEvent(Event.Pick(Event.Picker.DeadlineDate))
            vm.selectDate(Event.Picker.DeadlineDate, LocalDate.of(2027, 1, 1))
            vm.onEvent(Event.Pick(Event.Picker.DeadlineTime))
            vm.selectTime(Event.Picker.DeadlineTime, LocalTime.of(23, 0))
            vm.selectPhoto(photo)
        }
        compose.setContent {
            YappTheme { ImpromptuCreateContent(vm, onBack = {}, onCreated = { callbacks++ }) }
        }
        compose.waitUntil(5_000) { vm.uiState.value.form.canSubmit }
        val submit = compose.onNode(hasText(context.getString(DSR.string.impromptu_create)) and hasClickAction())
        submit.assertIsEnabled()
        val file = File(context.getExternalFilesDir(null), "impromptu-create-submit.png")
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        submit.performClick()
        compose.waitUntil(5_000) { callbacks == 1 }
        compose.runOnIdle {
            vm.onEvent(Event.Submit)
            vm.onVisible()
        }
        compose.waitForIdle()
        assertEquals(1, uploads)
        assertEquals(1, drafts.size)
        assertEquals(" open.kakao.com/o/test ", drafts.single().openChatUrl)
        assertEquals("photo-ref", drafts.single().photo.reference)
        assertEquals(1, callbacks)
    }
}
