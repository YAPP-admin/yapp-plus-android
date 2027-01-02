package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuEditDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditFailure
import com.yapp.plus.domain.impromptu.repository.ImpromptuEditRepository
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
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent as Event

@OptIn(ExperimentalCoroutinesApi::class)
class ImpromptuEditViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun hostKeepsExistingPhotoWithoutUploadAndSuccessIsNotResubmitted() =
        runTest {
            val repo = hostedRepository()
            val editor = Editor()
            val vm = model(repo, editor)
            advanceUntilIdle()
            val form = vm.uiState.value.form
            assertEquals(ImpromptuFeatureFixtures.detail.card.title, form.title)
            assertEquals(ImpromptuFeatureFixtures.IMAGE, form.existingPhotoUrl)
            assertNull(form.photoUri)
            assertTrue(form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Title, "updated"))
            vm.onEvent(Event.Submit)
            vm.onEvent(Event.Submit)
            advanceUntilIdle()
            assertEquals(1, editor.requests.size)
            assertEquals("updated", editor.requests.single().title)
            assertNull(editor.requests.single().photo)
            assertEquals(0, repo.uploadCalls)
            assertEquals(ImpromptuFeatureFixtures.ID, vm.uiState.value.createdId)
            assertTrue(repo.drafts.isEmpty())
        }

    @Test fun hostCanReplacePhotoAndSuccessIsNotResubmitted() =
        runTest {
            val repo = hostedRepository()
            val editor = Editor()
            val vm = model(repo, editor)
            advanceUntilIdle()
            val form = vm.uiState.value.form
            assertEquals(ImpromptuFeatureFixtures.detail.card.title, form.title)
            assertEquals(ImpromptuFeatureFixtures.IMAGE, form.existingPhotoUrl)
            assertNull(form.photoUri)
            assertTrue(form.canSubmit)
            vm.onEvent(Event.TextChanged(Event.Field.Title, "updated"))
            vm.selectPhoto("content://new/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.Submit)
            vm.onEvent(Event.Submit)
            advanceUntilIdle()
            assertEquals(1, editor.requests.size)
            assertEquals("updated", editor.requests.single().title)
            assertEquals(
                "photo-ref",
                editor.requests
                    .single()
                    .photo
                    ?.reference,
            )
            assertEquals(ImpromptuFeatureFixtures.ID, vm.uiState.value.createdId)
            assertEquals(1, repo.uploadCalls)
            assertTrue(repo.drafts.isEmpty())
        }

    @Test fun nonHostCannotEditAndClosedHostKeepsOriginalSchedule() =
        runTest {
            val denied = model(FakeImpromptuRepository(), Editor())
            advanceUntilIdle()
            assertEquals(ImpromptuMessage.Forbidden, denied.uiState.value.editLoadError)
            denied.selectPhoto("content://new/7")
            assertNull(denied.uiState.value.form.photoUri)
            val repo = hostedRepository()
            val original = ImpromptuFeatureFixtures.detail
            repo.detail = { YappResult.Success(original.copy(card = original.card.copy(isRecruiting = false))) }
            val editor = Editor()
            val vm = model(repo, editor)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.isEditable)
            assertFalse(vm.uiState.value.form.isScheduleEditable)
            vm.onEvent(Event.TextChanged(Event.Field.Capacity, "30"))
            vm.onEvent(Event.Pick(Event.Picker.StartsDate))
            assertEquals(original.card.capacity.toString(), vm.uiState.value.form.capacity)
            assertNull(vm.uiState.value.picker)
            vm.selectPhoto("content://new/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(Event.Submit)
            advanceUntilIdle()
            assertEquals(original.card.capacity, editor.requests.single().capacity)
            assertEquals(original.card.startsDate, editor.requests.single().startsDate)
        }

    @Test fun unconfirmedEditStaysLockedAndDoesNotRetry() =
        runTest {
            val repo = hostedRepository()
            val editor = Editor(result = YappResult.Failure(ImpromptuEditFailure.Unconfirmed))
            val saved = SavedStateHandle(mapOf("id" to ImpromptuFeatureFixtures.ID))
            val vm = model(repo, editor, saved)
            advanceUntilIdle()
            vm.selectPhoto("content://new/7")
            advanceUntilIdle()
            vm.onEvent(Event.Submit)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isCreationUnconfirmed)
            val restored = model(repo, editor, saved)
            advanceUntilIdle()
            restored.onEvent(Event.Submit)
            assertFalse(restored.uiState.value.form.canSubmit)
            assertEquals(1, editor.requests.size)
        }

    @Test fun startedIsBlockedAndDefiniteConflictRequiresRefresh() =
        runTest {
            val repo = hostedRepository()
            val started = model(repo, Editor(), clock = MutableImpromptuClock(Instant.parse("2027-01-03T15:00:00Z")))
            advanceUntilIdle()
            assertEquals(ImpromptuMessage.EditStarted, started.uiState.value.editLoadError)
            val editor = Editor(result = YappResult.Failure(ImpromptuEditFailure.Conflict))
            val vm = model(repo, editor)
            advanceUntilIdle()
            vm.selectPhoto("content://new/7")
            advanceUntilIdle()
            vm.onEvent(Event.Submit)
            advanceUntilIdle()
            assertEquals(ImpromptuMessage.EditConflict, vm.uiState.value.editLoadError)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.retryEdit()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            assertNull(vm.uiState.value.form.photoUri)
        }

    @Test fun removingReplacementReturnsToExistingPhotoWithoutUploading() =
        runTest {
            val repo = hostedRepository()
            val editor = Editor()
            val vm = model(repo, editor)
            advanceUntilIdle()
            vm.selectPhoto("content://new/7")
            advanceUntilIdle()
            vm.onEvent(Event.RemovePhoto)
            assertNull(vm.uiState.value.form.photoUri)
            assertEquals(ImpromptuFeatureFixtures.IMAGE, vm.uiState.value.form.existingPhotoUrl)
            vm.onEvent(Event.Submit)
            advanceUntilIdle()
            assertNull(editor.requests.single().photo)
            assertEquals(0, repo.uploadCalls)
        }

    private fun hostedRepository() =
        FakeImpromptuRepository().apply {
            members = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.people.copy(
                        participants = listOf(ImpromptuFeatureFixtures.host.copy(isMe = true)),
                    ),
                )
            }
        }

    private fun model(
        repository: FakeImpromptuRepository,
        editor: Editor,
        saved: SavedStateHandle = SavedStateHandle(mapOf("id" to ImpromptuFeatureFixtures.ID)),
        clock: MutableImpromptuClock = MutableImpromptuClock(),
    ) = ImpromptuCreateViewModel(
        saved,
        repository,
        ImpromptuPhotoReader {
            YappResult.Success(ImpromptuFeatureFixtures.local)
        },
        clock,
        editor,
    )

    private class Editor(
        val result: YappResult<Unit, ImpromptuEditFailure> = YappResult.Success(Unit),
    ) : ImpromptuEditRepository {
        val requests = mutableListOf<ImpromptuEditDraft>()

        override suspend fun editImpromptu(
            original: ImpromptuDetail,
            draft: ImpromptuEditDraft,
        ): YappResult<Unit, ImpromptuEditFailure> {
            requests += draft
            return result
        }
    }
}
