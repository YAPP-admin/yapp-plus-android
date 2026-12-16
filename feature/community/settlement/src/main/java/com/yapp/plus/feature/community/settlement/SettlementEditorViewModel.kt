package com.yapp.plus.feature.community.settlement

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import com.yapp.plus.feature.community.settlement.model.SettlementEditorState
import com.yapp.plus.feature.community.settlement.model.SettlementPhotoInput
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SettlementEditorViewModel
    @Inject
    constructor(
        private val repository: SettlementRepository,
    ) : BaseViewModel<SettlementEditorState, Nothing>(SettlementEditorState()) {
        private var opened = false

        fun load(
            afterpartyId: Long,
            settlementId: Long?,
        ) {
            if (opened) return
            opened = true
            viewModelScope.launch {
                val current =
                    if (settlementId == null) {
                        null
                    } else {
                        val result =
                            runRequest(
                                request = { repository.fetchEdit(afterpartyId, settlementId) },
                                onSuccess = { state, _ -> state },
                                onFailure = { state, reason -> loadingFailure(state, reason) },
                            )
                        when (result) {
                            is YappResult.Failure -> return@launch
                            is YappResult.Success -> result.value
                        }
                    }
                runRequest(
                    request = { repository.fetchCandidates(afterpartyId, settlementId) },
                    onSuccess = { _, candidates ->
                        val people = candidates.distinctBy { it.userId }
                        SettlementEditorState(
                            candidates = people,
                            selected = current?.recipientUserIds.orEmpty(),
                            bank = current?.account?.bank,
                            number = current?.account?.number.orEmpty(),
                            holder = current?.account?.holder.orEmpty(),
                            totalText = current?.totalAmount?.toString().orEmpty(),
                            amountOverride = current?.perPersonAmount?.toString(),
                            photos = current?.photos.orEmpty(),
                            revision = current?.revision,
                            financialLocked = (current?.paidCount ?: 0) > 0,
                            loading = false,
                        )
                    },
                    onFailure = ::loadingFailure,
                )
            }
        }

        fun edit(transform: (SettlementEditorState) -> SettlementEditorState) {
            updateState {
                if (it.loading || it.saving || it.blocked || it.financialLocked) {
                    it
                } else {
                    transform(it).copy(failure = null)
                }
            }
        }

        fun removePhoto(id: Long) {
            updateState {
                if (it.saving || it.blocked) it else it.copy(photos = it.photos.filterNot { photo -> photo.id == id })
            }
        }

        fun save(
            afterpartyId: Long,
            settlementId: Long?,
            readPhotos: List<suspend () -> SettlementPhotoInput?>,
        ) {
            val current = uiState.value
            val draft = current.draft() ?: return
            if (current.loading || current.saving || current.blocked || current.savedId != null) return
            if (draft.imageIds.size + readPhotos.size > SettlementDraft.MAX_PHOTOS) return
            updateState { it.copy(saving = true, failure = null) }
            viewModelScope.launch {
                try {
                    val ids = uploadPhotos(afterpartyId, settlementId, draft.imageIds, readPhotos) ?: return@launch
                    val request = draft.copy(imageIds = ids)
                    submit(afterpartyId, settlementId, current.revision, request)
                } finally {
                    updateState { it.copy(saving = false) }
                }
            }
        }

        private suspend fun submit(
            afterpartyId: Long,
            settlementId: Long?,
            revision: Long?,
            draft: SettlementDraft,
        ) {
            runRequest(
                request = {
                    if (settlementId == null) {
                        repository.createSettlement(afterpartyId, draft)
                    } else {
                        repository.updateSettlement(afterpartyId, settlementId, checkNotNull(revision), draft)
                    }
                },
                onSuccess = { state, detail: SettlementDetail ->
                    state.copy(savedId = detail.item.id, savedRecipientCount = detail.debtorCount)
                },
                onFailure = { state, reason -> submissionFailure(state, reason, settlementId == null) },
            )
        }

        private suspend fun uploadPhotos(
            afterpartyId: Long,
            settlementId: Long?,
            existingIds: List<Long>,
            readers: List<suspend () -> SettlementPhotoInput?>,
        ): List<Long>? {
            val ids = existingIds.toMutableList()
            for (read in readers) {
                val photo = read()
                if (photo == null) {
                    updateState { it.copy(failure = AfterpartyFailure.InvalidRequest) }
                    return null
                }
                val result =
                    runRequest(
                        request = {
                            repository.uploadPhoto(
                                afterpartyId,
                                settlementId,
                                photo.filename,
                                photo.contentType,
                                photo.bytes,
                            )
                        },
                        onSuccess = { state, _ -> state },
                        onFailure = { state, reason ->
                            state.copy(
                                failure = reason,
                                blocked = reason == AfterpartyFailure.SettlementVotingOpen,
                            )
                        },
                    )
                when (result) {
                    is YappResult.Success -> ids.add(result.value)
                    is YappResult.Failure -> return null
                }
            }
            return ids
        }

        private fun submissionFailure(
            state: SettlementEditorState,
            failure: AfterpartyFailure,
            creating: Boolean,
        ): SettlementEditorState {
            val blocked =
                failure == AfterpartyFailure.RevisionConflict ||
                    failure == AfterpartyFailure.FinancialEditLocked ||
                    failure == AfterpartyFailure.SettlementVotingOpen ||
                    (creating && failure == AfterpartyFailure.Unavailable)
            return state.copy(failure = failure, blocked = blocked)
        }

        private fun loadingFailure(
            state: SettlementEditorState,
            failure: AfterpartyFailure,
        ): SettlementEditorState = state.copy(loading = false, failure = failure, blocked = true)
    }
