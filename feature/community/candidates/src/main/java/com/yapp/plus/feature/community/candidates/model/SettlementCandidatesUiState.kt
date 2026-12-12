package com.yapp.plus.feature.community.candidates.model

import com.yapp.plus.domain.generation.model.Generation
import com.yapp.plus.domain.settlement.model.SettlementCandidate

data class SettlementCandidatesUiState(
    val candidates: List<SettlementCandidate> = emptyList(),
    val selected: Set<Long> = emptySet(),
    val query: String = "",
    val generations: List<Generation> = emptyList(),
    val selectedGenerationId: Long? = null,
    val generationOptionsLoaded: Boolean = false,
    val generationOptionsFailed: Boolean = false,
) {
    val canFilterByGeneration: Boolean
        get() =
            generations.isNotEmpty() &&
                (candidates.isEmpty() || candidates.any { it.generationIds.isNotEmpty() })

    val matchingCandidates: List<SettlementCandidate>
        get() =
            candidates.filter { candidate ->
                candidate.name.contains(query.trim(), ignoreCase = true) &&
                    (
                        !canFilterByGeneration ||
                            selectedGenerationId == null ||
                            selectedGenerationId in candidate.generationIds
                    )
            }
}
