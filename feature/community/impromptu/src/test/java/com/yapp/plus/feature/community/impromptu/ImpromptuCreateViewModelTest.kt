package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ImpromptuCreateViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun validatesPhotoAndFieldsThenSendsOnlyOneCreationWithUnchangedLink() =
        runTest {
            val repo = FakeImpromptuRepository()
            val gate = CompletableDeferred<YappResult<Long, ImpromptuFailure>>()
            repo.create = { gate.await() }
            val saved = SavedStateHandle()
            val vm = model(repo, saved)
            vm.fillValidForm()
            val rawLink = " open.kakao.com/o/abc "
            vm.onEvent(
                ImpromptuCreateEvent.TextChanged(ImpromptuCreateEvent.Field.OpenChat, rawLink),
            )
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.form.canSubmit)
            vm.onEvent(ImpromptuCreateEvent.Submit)
            vm.onEvent(ImpromptuCreateEvent.Submit)
            runCurrent()
            assertEquals(1, repo.uploadCalls)
            assertEquals(1, repo.drafts.size)
            assertEquals(rawLink, repo.drafts.single().openChatUrl)
            assertEquals(30, repo.drafts.single().capacity)
            assertFalse(vm.uiState.value.form.isEditable)
            gate.complete(YappResult.Success(ImpromptuFeatureFixtures.CREATED_ID))
            advanceUntilIdle()
            assertEquals(ImpromptuFeatureFixtures.CREATED_ID, vm.uiState.value.createdId)
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            val restored = model(repo, saved)
            assertEquals(ImpromptuFeatureFixtures.CREATED_ID, restored.uiState.value.createdId)
            assertFalse(restored.uiState.value.form.isEditable)
            assertEquals(1, repo.drafts.size)
        }

    @Test fun uploadFailureWaitsForExplicitRetryAndConfirmedFailureReusesValidReservation() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.upload = { YappResult.Failure(ImpromptuFailure.UploadFailed) }
            val vm = model(repo)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertEquals(1, repo.uploadCalls)
            assertTrue(repo.drafts.isEmpty())
            assertTrue(vm.uiState.value.form.canSubmit)
            repo.upload = { YappResult.Success(ImpromptuFeatureFixtures.uploaded) }
            repo.create = { YappResult.Failure(ImpromptuFailure.InvalidRequest) }
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertEquals(2, repo.uploadCalls)
            repo.create = { YappResult.Success(9) }
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertEquals(2, repo.uploadCalls)
            assertEquals(2, repo.drafts.size)
        }

    @Test fun expiredReservationIsUploadedAgainBeforeManualRetry() =
        runTest {
            val repo = FakeImpromptuRepository()
            val clock = MutableImpromptuClock()
            repo.create = { YappResult.Failure(ImpromptuFailure.InvalidRequest) }
            val vm = model(repo, clock = clock)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            clock.now = clock.now.plusSeconds(3600)
            repo.upload = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.uploaded.copy(
                        reference = "new-ref",
                        reservationExpiresAt = clock.now.plusSeconds(3600),
                    ),
                )
            }
            repo.create = { YappResult.Success(9) }
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertEquals(2, repo.uploadCalls)
            assertEquals(
                "new-ref",
                repo.drafts
                    .last()
                    .photo.reference,
            )
        }

    @Test fun unconfirmedCreationSurvivesRestorationAndCannotBeResubmitted() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.create = { YappResult.Failure(ImpromptuFailure.CreationUnconfirmed) }
            val saved = SavedStateHandle()
            val vm = model(repo, saved)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isCreationUnconfirmed)
            assertFalse(vm.uiState.value.form.canSubmit)
            vm.onEvent(ImpromptuCreateEvent.Submit)
            val restored = model(repo, saved)
            restored.selectPhoto("content://photos/8")
            restored.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertTrue(restored.uiState.value.isCreationUnconfirmed)
            assertFalse(restored.uiState.value.form.isEditable)
            assertEquals(1, repo.drafts.size)
            assertEquals(1, repo.uploadCalls)
        }

    @Test fun deadlineIsRecheckedAfterUploadAndExpiredInputNeverReachesCreate() =
        runTest {
            val repo = FakeImpromptuRepository()
            val clock = MutableImpromptuClock()
            val gate = CompletableDeferred<Unit>()
            repo.upload = {
                gate.await()
                YappResult.Success(ImpromptuFeatureFixtures.uploaded)
            }
            val vm = model(repo, clock = clock)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            runCurrent()
            clock.now = clock.now.plusSeconds(16 * 3600)
            gate.complete(Unit)
            advanceUntilIdle()
            assertTrue(repo.drafts.isEmpty())
            assertFalse(vm.uiState.value.form.canSubmit)
            assertTrue(vm.uiState.value.form.isEditable)
        }

    @Test fun restoringWhilePostWasInFlightRequiresCheckingTheListBeforeCreatingAgain() =
        runTest {
            val repo = FakeImpromptuRepository()
            val gate = CompletableDeferred<YappResult<Long, ImpromptuFailure>>()
            repo.create = { gate.await() }
            val saved = SavedStateHandle()
            val vm = model(repo, saved)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            runCurrent()
            assertEquals(true, saved.get<Boolean>(ImpromptuCreateViewModel.CREATION_PENDING))
            val restored = model(repo, saved)
            assertTrue(restored.uiState.value.isCreationUnconfirmed)
            restored.onEvent(ImpromptuCreateEvent.Submit)
            runCurrent()
            assertEquals(1, repo.drafts.size)
            gate.complete(YappResult.Success(ImpromptuFeatureFixtures.CREATED_ID))
            advanceUntilIdle()
        }

    @Test fun uncertainHttpFailureAlsoPreventsManualRetry() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.create = { YappResult.Failure(ImpromptuFailure.Unavailable) }
            val vm = model(repo)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            assertTrue(vm.uiState.value.isCreationUnconfirmed)
            assertFalse(vm.uiState.value.form.isEditable)
            assertEquals(1, repo.drafts.size)
        }

    @Test fun expiredUploadResultNeverReachesCreationAndCanBeRetried() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.upload = {
                YappResult.Success(
                    ImpromptuFeatureFixtures.uploaded.copy(
                        reservationExpiresAt = ImpromptuFeatureFixtures.now,
                    ),
                )
            }
            val vm = model(repo)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertTrue(repo.drafts.isEmpty())
            assertTrue(vm.uiState.value.form.canSubmit)
            repo.upload = { YappResult.Success(ImpromptuFeatureFixtures.uploaded) }
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertEquals(2, repo.uploadCalls)
            assertEquals(1, repo.drafts.size)
        }

    @Test fun invalidReservationOrReplacingSelectedPhotoRequiresNewUpload() =
        runTest {
            val repo = FakeImpromptuRepository()
            repo.create = { YappResult.Failure(ImpromptuFailure.InvalidRequest) }
            val vm = model(repo)
            vm.fillValidForm()
            vm.selectPhoto("content://photos/7")
            advanceUntilIdle()
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            vm.selectPhoto("content://photos/8")
            advanceUntilIdle()
            repo.create = { YappResult.Failure(ImpromptuFailure.InvalidPhoto) }
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            repo.create = { YappResult.Success(9) }
            vm.onEvent(ImpromptuCreateEvent.Submit)
            advanceUntilIdle()
            assertEquals(3, repo.uploadCalls)
            assertEquals(3, repo.drafts.size)
        }

    private fun model(
        repo: FakeImpromptuRepository,
        saved: SavedStateHandle = SavedStateHandle(),
        clock: java.time.Clock = ImpromptuFeatureFixtures.clock,
    ) = ImpromptuCreateViewModel(
        saved,
        repo,
        ImpromptuPhotoReader {
            YappResult.Success(ImpromptuFeatureFixtures.local)
        },
        clock,
    )
}
