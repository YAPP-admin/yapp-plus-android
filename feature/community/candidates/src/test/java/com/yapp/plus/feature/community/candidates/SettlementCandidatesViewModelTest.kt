package com.yapp.plus.feature.community.candidates

import com.yapp.plus.domain.generation.model.Generation
import com.yapp.plus.domain.generation.model.GenerationFailure
import com.yapp.plus.domain.generation.repository.GenerationRepository
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettlementCandidatesViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun sortsGenerationsSelectsLatestAndKeepsSelectedUsersWhenGenerationChanges() {
        val repository = FakeGenerationRepository(YappResult.Success(generations.reversed()))
        val viewModel = SettlementCandidatesViewModel(repository)
        val selectedCandidate = candidate(1)
        viewModel.initCandidates(listOf(selectedCandidate, candidate(2)), setOf(selectedCandidate.userId))

        viewModel.loadGenerations()

        assertEquals(generations, viewModel.uiState.value.generations)
        assertEquals(29L, viewModel.uiState.value.selectedGenerationId)
        viewModel.selectGeneration(27)
        assertEquals(27L, viewModel.uiState.value.selectedGenerationId)
        assertEquals(setOf(selectedCandidate.userId), viewModel.uiState.value.selected)

        viewModel.toggleCandidate(userId = 2, checked = true)
        viewModel.selectGeneration(28)
        assertEquals(setOf(1L, 2L), viewModel.uiState.value.selected)
    }

    @Test
    fun retriesGenerationLookupAfterFailure() {
        val repository = FakeGenerationRepository(YappResult.Failure(GenerationFailure.Unavailable))
        val viewModel = SettlementCandidatesViewModel(repository)

        viewModel.loadGenerations()
        assertTrue(viewModel.uiState.value.generationOptionsFailed)
        assertFalse(viewModel.uiState.value.generationOptionsLoaded)

        repository.result = YappResult.Success(generations)
        viewModel.loadGenerations(retry = true)

        assertFalse(viewModel.uiState.value.generationOptionsFailed)
        assertTrue(viewModel.uiState.value.generationOptionsLoaded)
        assertEquals(29L, viewModel.uiState.value.selectedGenerationId)
        assertEquals(2, repository.requests)
    }

    private fun candidate(userId: Long) =
        SettlementCandidate(
            userId = userId,
            name = "후보$userId",
            teamName = null,
            position = UserPosition.ANDROID,
            generationIds = listOf(29, 27),
        )

    private class FakeGenerationRepository(
        var result: YappResult<List<Generation>, GenerationFailure>,
    ) : GenerationRepository {
        var requests = 0

        override suspend fun fetchGenerations(): YappResult<List<Generation>, GenerationFailure> {
            requests++
            return result
        }
    }

    private companion object {
        val generations =
            listOf(
                Generation(id = 29, number = 29, name = "29기"),
                Generation(id = 28, number = 28, name = "28기"),
                Generation(id = 27, number = 27, name = "27기"),
            )
    }
}
