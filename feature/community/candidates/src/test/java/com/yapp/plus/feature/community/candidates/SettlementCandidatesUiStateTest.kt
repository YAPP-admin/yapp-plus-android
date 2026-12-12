package com.yapp.plus.feature.community.candidates

import com.yapp.plus.domain.generation.model.Generation
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.feature.community.candidates.model.SettlementCandidatesUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettlementCandidatesUiStateTest {
    @Test
    fun filtersBySelectedGenerationAndNameWhileMultiGenerationCandidateAppearsInEach() {
        val multiGenerationCandidate = candidate(1, "한나", listOf(29, 28))
        val candidates =
            listOf(
                multiGenerationCandidate,
                candidate(2, "한수", listOf(28)),
                candidate(3, "민지", listOf(27)),
            )
        val state =
            SettlementCandidatesUiState(
                candidates = candidates,
                selected = setOf(multiGenerationCandidate.userId),
                query = " 한 ",
                generations = generations,
                selectedGenerationId = 29,
            )

        assertTrue(state.canFilterByGeneration)
        assertEquals(listOf(multiGenerationCandidate), state.matchingCandidates)

        val nextGeneration = state.copy(selectedGenerationId = 28)
        assertEquals(listOf(multiGenerationCandidate, candidates[1]), nextGeneration.matchingCandidates)
        assertEquals(setOf(multiGenerationCandidate.userId), nextGeneration.selected)
    }

    @Test
    fun preservesNameSearchWhenGenerationIdsAreUnavailable() {
        val candidates = listOf(candidate(1, "한나", emptyList()), candidate(2, "민수", emptyList()))
        val state =
            SettlementCandidatesUiState(
                candidates = candidates,
                query = " 민 ",
                generations = generations,
                selectedGenerationId = 29,
            )

        assertFalse(state.canFilterByGeneration)
        assertEquals(listOf(candidates[1]), state.matchingCandidates)

        val emptyGenerationList = state.copy(generations = emptyList())
        assertFalse(emptyGenerationList.canFilterByGeneration)
        assertEquals(listOf(candidates[1]), emptyGenerationList.matchingCandidates)
    }

    private fun candidate(
        userId: Long,
        name: String,
        generationIds: List<Long>,
    ) = SettlementCandidate(
        userId = userId,
        name = name,
        teamName = null,
        position = UserPosition.ANDROID,
        generationIds = generationIds,
    )

    private val generations =
        listOf(
            Generation(id = 29, number = 29, name = "29기"),
            Generation(id = 28, number = 28, name = "28기"),
            Generation(id = 27, number = 27, name = "27기"),
        )
}
