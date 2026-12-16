package com.yapp.plus.feature.community.settlement

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.feature.community.settlement.model.SettlementPhotoInput
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettlementEditorVotingTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun votingOpenCandidateFailureBlocksNewEditor() =
        runTest {
            val repository = FakeSettlementEditorRepository()
            repository.candidateFailure = AfterpartyFailure.SettlementVotingOpen
            val viewModel = SettlementEditorViewModel(repository)

            viewModel.load(9, null)

            assertEquals(AfterpartyFailure.SettlementVotingOpen, viewModel.uiState.value.failure)
            assertTrue(viewModel.uiState.value.blocked)
            assertFalse(viewModel.uiState.value.loading)
        }

    @Test
    fun votingOpenCreationFailureBlocksDuplicateSubmission() =
        runTest {
            val repository = FakeSettlementEditorRepository()
            repository.createFailure = AfterpartyFailure.SettlementVotingOpen
            val viewModel = readyEditor(repository)

            viewModel.save(9, null, emptyList())
            viewModel.save(9, null, emptyList())

            assertEquals(1, repository.createCalls)
            assertEquals(AfterpartyFailure.SettlementVotingOpen, viewModel.uiState.value.failure)
            assertTrue(viewModel.uiState.value.blocked)
            assertFalse(viewModel.uiState.value.saving)
        }

    @Test
    fun votingOpenPhotoReservationStopsCreationAndBlocksEditor() =
        runTest {
            val repository = FakeSettlementEditorRepository()
            repository.uploadResult = YappResult.Failure(AfterpartyFailure.SettlementVotingOpen)
            val viewModel = readyEditor(repository)

            viewModel.save(9, null, listOf({ SettlementPhotoInput(byteArrayOf(1), "image/png") }))

            assertEquals(0, repository.createCalls)
            assertEquals(AfterpartyFailure.SettlementVotingOpen, viewModel.uiState.value.failure)
            assertTrue(viewModel.uiState.value.blocked)
            assertFalse(viewModel.uiState.value.saving)
        }

    @Test
    fun existingSettlementKeepsItsEditIdAndUsesUpdate() =
        runTest {
            val repository = FakeSettlementEditorRepository()
            val viewModel = SettlementEditorViewModel(repository)

            viewModel.load(9, 13)
            viewModel.save(9, 13, emptyList())

            assertEquals(listOf<Long?>(13), repository.candidateSettlementIds)
            assertEquals(1, repository.updateCalls)
            assertEquals(0, repository.createCalls)
            assertEquals(13L, viewModel.uiState.value.savedId)
        }

    private fun readyEditor(repository: FakeSettlementEditorRepository): SettlementEditorViewModel {
        val viewModel = SettlementEditorViewModel(repository)
        viewModel.load(9, null)
        viewModel.edit {
            it.copy(
                selected = setOf(2),
                bank = SettlementBank.TOSS,
                number = "123456",
                holder = "정산자",
                totalText = "1000",
            )
        }
        return viewModel
    }
}
