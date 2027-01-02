package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalTime
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent as Event

@OptIn(ExperimentalCoroutinesApi::class)
class ImpromptuCreateInputViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun rawInputsAndDatesRestoreWithoutRestoringPhotoPermission() =
        runTest {
            val saved = SavedStateHandle()
            val vm = model(saved)
            vm.fill()
            vm.onEvent(Event.TextChanged(Event.Field.OpenChat, " open.kakao.com/o/test "))
            vm.onEvent(Event.TimeUndecidedChanged(true))
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            val restored = model(saved)
            assertEquals(" title ", restored.uiState.value.form.title)
            assertEquals(" open.kakao.com/o/test ", restored.uiState.value.form.openChatUrl)
            assertEquals(ImpromptuFeatureFixtures.date, restored.uiState.value.form.startsDate)
            assertTrue(restored.uiState.value.form.isTimeUndecided)
            assertNull(restored.uiState.value.form.photoUri)
            assertFalse(restored.uiState.value.form.canSubmit)
        }

    @Test fun validationUsesDomainLimitsAndRejectsWrongPickerCallbacks() =
        runTest {
            val vm = model()
            vm.fill()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "31"))
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "30"))
            vm.onEvent(Event.TextChanged(Event.Field.Title, "x".repeat(31)))
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Title, "title"))
            vm.onEvent(Event.Pick(Event.Picker.StartsDate))
            vm.selectDate(Event.Picker.DeadlineDate, ImpromptuFeatureFixtures.date.plusDays(1))
            vm.selectPhoto("content://photos/stale")
            assertEquals(Event.Picker.StartsDate, vm.uiState.value.picker)
            assertEquals("content://photos/7", vm.uiState.value.form.photoUri)
            vm.closePicker()
            vm.onEvent(Event.Pick(Event.Picker.StartsTime))
            vm.onEvent(Event.TimeUndecidedChanged(true))
            vm.selectTime(Event.Picker.StartsTime, LocalTime.NOON)
            assertNull(vm.uiState.value.picker)
            assertNull(vm.uiState.value.form.startsTime)
            assertTrue(vm.uiState.value.form.canSubmit)
        }

    @Test fun busyPhotoRejectsDuplicatesAndInvalidPhotoNeverEnablesSubmission() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            var reads = 0
            val reader =
                ImpromptuPhotoReader {
                    reads++
                    gate.await()
                    YappResult.Failure(ImpromptuFailure.InvalidPhoto)
                }
            val vm = model(reader = reader)
            vm.fill()
            vm.selectPhoto("content://photos/7")
            vm.selectPhoto("content://photos/8")
            runCurrent()
            assertEquals(1, reads)
            assertFalse(vm.uiState.value.form.isEditable)
            gate.complete(Unit)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.isEditable)
            assertNull(vm.uiState.value.form.photoUri)
            assertFalse(vm.uiState.value.form.canSubmit)
        }

    @Test fun stalePreviewFailureDoesNotClearSelectedPhotoAndRemovalInvalidatesForm() =
        runTest {
            val vm = model()
            vm.fill()
            vm.selectPhoto("content://photos/current")
            advanceUntilIdle()
            vm.onEvent(Event.PhotoFailed("content://photos/old"))
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.selectPhoto(null)
            assertEquals("content://photos/current", vm.uiState.value.form.photoUri)
            vm.onEvent(Event.RemovePhoto)
            assertNull(vm.uiState.value.form.photoUri)
            assertFalse(vm.uiState.value.form.canSubmit)
        }

    private fun model(
        saved: SavedStateHandle = SavedStateHandle(),
        reader: ImpromptuPhotoReader =
            ImpromptuPhotoReader {
                YappResult.Success(ImpromptuLocalPhoto(PhotoMimeType.PNG, byteArrayOf(1)))
            },
    ) = ImpromptuCreateViewModel(saved, FakeImpromptuRepository(), reader, ImpromptuFeatureFixtures.clock)

    private fun ImpromptuCreateViewModel.fill() {
        onEvent(Event.TextChanged(Event.Field.Title, " title "))
        onEvent(Event.TextChanged(Event.Field.Body, "body"))
        onEvent(Event.TextChanged(Event.Field.Capacity, "30"))
        onEvent(Event.Pick(Event.Picker.StartsDate))
        selectDate(Event.Picker.StartsDate, ImpromptuFeatureFixtures.date)
        onEvent(Event.Pick(Event.Picker.DeadlineDate))
        selectDate(Event.Picker.DeadlineDate, ImpromptuFeatureFixtures.date.minusDays(1))
        onEvent(Event.Pick(Event.Picker.DeadlineTime))
        selectTime(Event.Picker.DeadlineTime, LocalTime.of(23, 0))
    }
}
