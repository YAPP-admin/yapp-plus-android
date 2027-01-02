package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent as Event

@OptIn(ExperimentalCoroutinesApi::class)
class ImpromptuCreateValidationTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun emptyFieldsAreIncompleteRatherThanErrorsAndInvalidInputClearsWhenCorrected() =
        runTest {
            val vm = model()
            assertEquals(ImpromptuCreateErrors(), vm.uiState.value.form.errors)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Title, "x".repeat(31)))
            vm.onEvent(Event.TextChanged(Event.Field.Body, " ".repeat(2)))
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "55"))
            val errors = vm.uiState.value.form.errors
            assertTrue(errors.title && errors.body && errors.capacity)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, ""))
            assertFalse(vm.uiState.value.form.errors.capacity)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Title, "번개"))
            vm.onEvent(Event.TextChanged(Event.Field.Body, "내용"))
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "2"))
            assertEquals(ImpromptuCreateErrors(), vm.uiState.value.form.errors)
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "1"))
            assertTrue(vm.uiState.value.form.errors.capacity)
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "30"))
            assertTrue(vm.uiState.value.form.canSubmit)
        }

    @Test fun reportedJanuaryTenDeadlineIsInvalidForJanuaryTwoButValidForSameDateWithoutTime() =
        runTest {
            val clock = MutableImpromptuClock(Instant.parse("2027-01-02T05:52:00Z"))
            val vm = model(clock)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            val januaryTwo = LocalDate.of(2027, 1, 2)
            val januaryTen = LocalDate.of(2027, 1, 10)
            vm.onEvent(Event.Pick(Event.Picker.DeadlineDate))
            vm.selectDate(Event.Picker.DeadlineDate, januaryTwo)
            vm.onEvent(Event.Pick(Event.Picker.DeadlineTime))
            vm.selectTime(Event.Picker.DeadlineTime, LocalTime.of(14, 46))
            assertEquals(ImpromptuDeadlineError.Past, vm.uiState.value.form.errors.deadline)
            vm.onEvent(Event.Pick(Event.Picker.DeadlineDate))
            vm.selectDate(Event.Picker.DeadlineDate, januaryTen)
            vm.onEvent(Event.Pick(Event.Picker.DeadlineTime))
            vm.selectTime(Event.Picker.DeadlineTime, LocalTime.of(15, 46))
            assertEquals(ImpromptuDeadlineError.AfterStartDate, vm.uiState.value.form.errors.deadline)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.Pick(Event.Picker.StartsDate))
            vm.selectDate(Event.Picker.StartsDate, januaryTen)
            vm.onEvent(Event.TimeUndecidedChanged(true))
            assertNull(vm.uiState.value.form.errors.deadline)
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.TimeUndecidedChanged(false))
            vm.onEvent(Event.Pick(Event.Picker.StartsTime))
            vm.selectTime(Event.Picker.StartsTime, LocalTime.of(15, 45))
            assertEquals(ImpromptuDeadlineError.AfterStartTime, vm.uiState.value.form.errors.deadline)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.Pick(Event.Picker.StartsTime))
            vm.selectTime(Event.Picker.StartsTime, LocalTime.of(15, 46))
            assertNull(vm.uiState.value.form.errors.deadline)
            assertTrue(vm.uiState.value.form.canSubmit)
        }

    @Test fun elapsedDeadlineRecomputesBothErrorAndSubmissionWithoutEditing() =
        runTest {
            val clock = MutableImpromptuClock(Instant.parse("2027-01-01T13:59:59Z"))
            val vm = model(clock)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            assertEquals(1_000L, vm.validationRefreshDelay())
            clock.now = clock.now.plusSeconds(1)
            vm.onVisible()
            assertEquals(ImpromptuDeadlineError.Past, vm.uiState.value.form.errors.deadline)
            assertFalse(vm.uiState.value.form.canSubmit)
        }

    private fun model(clock: MutableImpromptuClock = MutableImpromptuClock()) =
        ImpromptuCreateViewModel(
            SavedStateHandle(),
            FakeImpromptuRepository(),
            ImpromptuPhotoReader { YappResult.Success(ImpromptuFeatureFixtures.local) },
            clock,
        )
}
