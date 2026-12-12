package com.yapp.plus.feature.community.candidates

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.generation.repository.GenerationRepository
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.feature.community.candidates.model.SettlementCandidatesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class SettlementCandidatesViewModel
    @Inject
    constructor(
        private val generationRepository: GenerationRepository,
    ) : BaseViewModel<SettlementCandidatesUiState, Nothing>(SettlementCandidatesUiState()) {
        private var generationLoadJob: Job? = null

        fun initCandidates(
            candidates: List<SettlementCandidate>,
            selected: Set<Long>,
        ) {
            updateState { it.copy(candidates = candidates, selected = selected) }
        }

        fun updateQuery(query: String) {
            updateState { it.copy(query = query) }
        }

        fun loadGenerations(retry: Boolean = false) {
            val current = uiState.value
            if (generationLoadJob?.isActive == true || (current.generationOptionsLoaded && !retry)) return

            generationLoadJob =
                launchRequest(
                    request = generationRepository::fetchGenerations,
                    onStart = { it.copy(generationOptionsFailed = false) },
                    onSuccess = { state, result ->
                        val generations = result.sortedByDescending { it.number }
                        val selectedGenerationId =
                            state.selectedGenerationId
                                ?.takeIf { selectedId -> generations.any { it.id == selectedId } }
                                ?: generations.firstOrNull()?.id
                        state.copy(
                            generations = generations,
                            selectedGenerationId = selectedGenerationId,
                            generationOptionsLoaded = true,
                            generationOptionsFailed = false,
                        )
                    },
                    onFailure = { state, _ -> state.copy(generationOptionsFailed = true) },
                )
        }

        fun selectGeneration(generationId: Long) {
            updateState { current ->
                if (current.generations.any { it.id == generationId }) {
                    current.copy(selectedGenerationId = generationId)
                } else {
                    current
                }
            }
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
