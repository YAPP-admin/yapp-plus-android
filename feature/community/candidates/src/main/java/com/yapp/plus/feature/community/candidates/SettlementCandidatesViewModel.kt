package com.yapp.plus.feature.community.candidates

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.feature.community.candidates.model.SettlementCandidatesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettlementCandidatesViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
    ) : BaseViewModel<SettlementCandidatesUiState, Nothing>(SettlementCandidatesUiState()) {
        fun initCandidates(
            candidates: List<SettlementCandidate>,
            selected: Set<Long>,
        ) {
            updateState { it.copy(candidates = candidates, selected = selected) }
        }

        fun updateQuery(query: String) {
            updateState { it.copy(query = query) }
        }

        fun toggleCandidate(
            userId: Long,
            checked: Boolean,
        ) {
            updateState { current ->
                val newSelected = if (checked) current.selected + userId else current.selected - userId
                current.copy(selected = newSelected)
            }
        }

        fun removeCandidate(userId: Long) {
            updateState { current ->
                current.copy(selected = current.selected - userId)
            }
        }
    }
