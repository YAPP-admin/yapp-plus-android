package com.yapp.plus.feature.community.impromptu

import android.graphics.Bitmap
import android.view.View
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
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
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.SavedStateHandle
import androidx.test.espresso.Espresso
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import org.hamcrest.Matcher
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
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.atomic.AtomicReference
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent as Event

@RunWith(AndroidJUnit4::class)
class ImpromptuCreateValidationUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun invalidCapacityAndDeadlineExplainDisabledButtonAndCorrectedDatesEnableIt() {
        val context = compose.activity
        val photo = requireNotNull(context.impromptuCreatePreviewState().photoUri)
        val now = AtomicReference(Instant.parse("2027-01-02T05:52:59Z"))
        val clock =
            object : Clock() {
                override fun instant(): Instant = now.get()

                override fun getZone(): ZoneId = ZoneOffset.UTC

                override fun withZone(zone: ZoneId): Clock = fixed(instant(), zone)
            }
        lateinit var vm: ImpromptuCreateViewModel
        compose.runOnUiThread {
            vm =
                ImpromptuCreateViewModel(
                    SavedStateHandle(),
                    ImpromptuDetailReadTestRepository(context),
                    ImpromptuPhotoReader {
                        YappResult.Success(ImpromptuLocalPhoto(PhotoMimeType.PNG, byteArrayOf(1, 2, 3)))
                    },
                    clock,
                )
            vm.onEvent(Event.TextChanged(Event.Field.Title, "테스트 번개"))
            vm.onEvent(Event.TextChanged(Event.Field.Body, "테스트 본문"))
            vm.onEvent(Event.Pick(Event.Picker.StartsDate))
            vm.selectDate(Event.Picker.StartsDate, LocalDate.of(2027, 1, 2))
            vm.onEvent(Event.TimeUndecidedChanged(true))
            vm.onEvent(Event.Pick(Event.Picker.DeadlineDate))
            vm.selectDate(Event.Picker.DeadlineDate, LocalDate.of(2027, 1, 2))
            vm.onEvent(Event.Pick(Event.Picker.DeadlineTime))
            vm.selectTime(Event.Picker.DeadlineTime, LocalTime.of(14, 46))
            vm.selectPhoto(photo)
        }
        compose.setContent { YappTheme { ImpromptuCreateContent(vm, onBack = {}, onCreated = {}) } }
        val submit = compose.onNode(hasText(text(DSR.string.impromptu_create)) and hasClickAction())
        val capacity = compose.onNodeWithContentDescription(text(DSR.string.impromptu_maximum_hint))
        capacity.performScrollTo().performTextReplacement("55")
        Espresso.closeSoftKeyboard()
        val capacityError = compose.onNodeWithText(text(DSR.string.impromptu_capacity_validation))
        val pastError = compose.onNodeWithText(text(DSR.string.impromptu_deadline_past))
        capacityError.performScrollTo().assertIsDisplayed()
        pastError.performScrollTo().assertIsDisplayed()
        for (message in listOf(DSR.string.impromptu_capacity_validation, DSR.string.impromptu_deadline_past)) {
            compose
                .onNode(
                    SemanticsMatcher.expectValue(SemanticsProperties.Error, text(message)),
                    useUnmergedTree = true,
                ).assertExists()
        }
        submit.assertIsNotEnabled()
        capture("impromptu-validation-invalid.png")

        capacity.performScrollTo().performTextReplacement("3")
        Espresso.closeSoftKeyboard()
        capacityError.assertDoesNotExist()
        pickDate(DSR.string.impromptu_pick_deadline_date, LocalDate.of(2027, 1, 10))
        pickTime(15, 46)
        val afterDate = compose.onNodeWithText(text(DSR.string.impromptu_deadline_after_date))
        afterDate.performScrollTo().assertIsDisplayed()
        submit.assertIsNotEnabled()
        capture("impromptu-validation-date-conflict.png")
        pickDate(DSR.string.impromptu_pick_start_date, LocalDate.of(2027, 1, 10))
        afterDate.assertDoesNotExist()
        submit.assertIsEnabled()

        // Reproduce the reported second screenshot: Jan 10 at 15:46, Jan 14 at 06:46, 55 people.
        compose.onNodeWithText(text(DSR.string.impromptu_time_later)).performScrollTo().performClick()
        pickTime(15, 46, DSR.string.impromptu_pick_start_time)
        pickDate(DSR.string.impromptu_pick_deadline_date, LocalDate.of(2027, 1, 14))
        pickTime(6, 46)
        capacity.performScrollTo().performTextReplacement("55")
        Espresso.closeSoftKeyboard()
        val form = vm.uiState.value.form
        assertEquals(LocalDate.of(2027, 1, 10), form.startsDate)
        assertEquals(LocalTime.of(15, 46), form.selectedTime)
        assertEquals(LocalDate.of(2027, 1, 14), form.deadlineDate)
        assertEquals(LocalTime.of(6, 46), form.deadlineTime)
        assertEquals("55", form.capacity)
        val afterStart = compose.onNodeWithText(text(DSR.string.impromptu_deadline_after_start))
        afterStart.performScrollTo().assertIsDisplayed()
        capacityError.performScrollTo().assertIsDisplayed()
        submit.assertIsNotEnabled()
        capture("impromptu-validation-reported.png")
        pickDate(DSR.string.impromptu_pick_deadline_date, LocalDate.of(2027, 1, 10))
        pickTime(15, 46)
        afterStart.assertDoesNotExist()
        capacity.performScrollTo().performTextReplacement("30")
        Espresso.closeSoftKeyboard()
        capacityError.assertDoesNotExist()
        submit.assertIsEnabled()

        // A deadline one second ahead expires while the screen remains visible.
        pickDate(DSR.string.impromptu_pick_deadline_date, LocalDate.of(2027, 1, 2))
        pickTime(14, 53)
        submit.assertIsEnabled()
        now.set(Instant.parse("2027-01-02T05:53:00Z"))
        compose.waitUntil(5_000) { vm.uiState.value.form.errors.deadline == ImpromptuDeadlineError.Past }
        pastError.performScrollTo().assertIsDisplayed()
        submit.assertIsNotEnabled()
    }

    private fun pickDate(
        description: Int,
        date: LocalDate,
    ) {
        compose.onNodeWithContentDescription(text(description)).performScrollTo().performClick()
        Espresso.onView(isAssignableFrom(DatePicker::class.java)).inRoot(isDialog()).perform(
            pickerAction(DatePicker::class.java) { it.updateDate(date.year, date.monthValue - 1, date.dayOfMonth) },
        )
        Espresso.onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
    }

    private fun pickTime(
        hour: Int,
        minute: Int,
        description: Int = DSR.string.impromptu_pick_deadline_time,
    ) {
        compose
            .onNodeWithContentDescription(
                text(description),
            ).performScrollTo()
            .performClick()
        Espresso.onView(isAssignableFrom(TimePicker::class.java)).inRoot(isDialog()).perform(
            pickerAction(TimePicker::class.java) {
                it.hour = hour
                it.minute = minute
            },
        )
        Espresso.onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
    }

    private fun <T : View> pickerAction(
        type: Class<T>,
        change: (T) -> Unit,
    ): ViewAction =
        object : ViewAction {
            override fun getConstraints(): Matcher<View> = isAssignableFrom(type)

            override fun getDescription(): String = "Set native date or time"

            override fun perform(
                uiController: UiController,
                view: View,
            ) {
                change(requireNotNull(type.cast(view)))
                uiController.loopMainThreadUntilIdle()
            }
        }

    private fun text(id: Int) = compose.activity.getString(id)

    private fun capture(name: String) {
        val file = File(compose.activity.getExternalFilesDir(null), name)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
