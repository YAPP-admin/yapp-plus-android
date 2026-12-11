package com.yapp.plus.feature.community.candidates.model

import com.yapp.plus.domain.settlement.model.SettlementCandidate

data class SettlementCandidatesUiState(
    val candidates: List<SettlementCandidate> = emptyList(),
    val selected: Set<Long> = emptySet(),
    val query: String = "",
)
