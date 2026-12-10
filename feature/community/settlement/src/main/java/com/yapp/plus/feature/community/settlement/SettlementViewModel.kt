package com.yapp.plus.feature.community.settlement

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import com.yapp.plus.feature.community.settlement.model.SettlementScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val RECIPIENT_REQUEST_BATCH_SIZE = 4

@HiltViewModel
internal class SettlementViewModel
    @Inject
    constructor(
        private val repository: SettlementRepository,
        private val parties: AfterpartyRepository,
    ) : BaseViewModel<SettlementScreenState, Nothing>(SettlementScreenState()) {
        private var operation: Job? = null
        private var peopleLoad: Job? = null

        fun load(
            afterpartyId: Long,
            settlementId: Long,
        ) {
            if (operation?.isActive == true) return
            operation = viewModelScope.launch { fetchDetail(afterpartyId, settlementId) }
        }

        fun selectFilter(filter: SettlementPaymentStatus) {
            val detail =
                uiState.value.detail
                    .valueOrNull()
                    ?.takeIf { it.item.isCreator } ?: return
            if (uiState.value.filter == filter) return
            updateState { it.copy(filter = filter, people = null) }
            loadPeople(detail, filter)
        }

        fun updatePayment(
            settlementId: Long,
            status: SettlementPaymentStatus,
        ) {
            val current = uiState.value
            if (current.submittingSettlementId != null) return
            val detail =
                current.payments.valueOrNull()?.firstOrNull { it.item.id == settlementId }
                    ?: current.detail.valueOrNull()?.takeIf { it.item.id == settlementId }
                    ?: return
            val payment = detail.item.paymentStatus
            if (detail.item.isCreator || payment == null || payment == status) return

            operation?.cancel()
            updateState {
                it.copy(submittingSettlementId = settlementId, failure = null, paymentCompleted = false)
            }
            operation = viewModelScope.launch { submitPayment(detail, status) }
        }

        fun dismissPaymentNotice() {
            updateState { it.copy(paymentCompleted = false) }
        }

        private suspend fun submitPayment(
            detail: SettlementDetail,
            status: SettlementPaymentStatus,
        ) {
            val item = detail.item
            try {
                runRequest(
                    request = { repository.updatePayment(item.afterpartyId, item.id, status) },
                    onSuccess = { state, payment -> applyPayment(state, detail, payment) },
                    onFailure = { state, reason -> state.copy(failure = reason) },
                )
            } finally {
                updateState { it.copy(submittingSettlementId = null) }
            }
        }

        private fun applyPayment(
            current: SettlementScreenState,
            detail: SettlementDetail,
            status: SettlementPaymentStatus,
        ): SettlementScreenState {
            val id = detail.item.id
            val changed = detail.copy(item = detail.item.copy(paymentStatus = status))
            val currentDetail = current.detail.valueOrNull()
            return current.copy(
                detail =
                    if (currentDetail?.item?.id == id) {
                        YappResult.Success(changed)
                    } else {
                        current.detail
                    },
                payments =
                    current.payments.valueOrNull()?.let { payments ->
                        YappResult.Success(payments.map { if (it.item.id == id) changed else it })
                    } ?: current.payments,
                paymentCompleted = status == SettlementPaymentStatus.PAID,
            )
        }

        private suspend fun fetchDetail(
            afterpartyId: Long,
            settlementId: Long,
        ) = coroutineScope {
            val party = async { parties.fetchAfterparty(afterpartyId).valueOrNull() }
            val detail =
                runRequest(
                    request = { repository.fetchSettlement(afterpartyId, settlementId) },
                    onSuccess = { state, value -> state.copy(detail = YappResult.Success(value)) },
                    onFailure = { state, reason -> state.copy(detail = YappResult.Failure(reason)) },
                ).valueOrNull()
            if (detail != null) {
                if (detail.item.isCreator) {
                    loadPeople(detail, uiState.value.filter)
                    runRequest(
                        request = { repository.fetchSummary(afterpartyId, settlementId) },
                        onSuccess = { state, value -> state.copy(summary = YappResult.Success(value)) },
                        onFailure = { state, reason -> state.copy(summary = YappResult.Failure(reason)) },
                    )
                } else {
                    runRequest(
                        request = { loadPayments(detail) },
                        onSuccess = { state, value -> state.copy(payments = YappResult.Success(value)) },
                        onFailure = { state, reason -> state.copy(payments = YappResult.Failure(reason)) },
                    )
                }
            }
            val event = party.await()
            updateState { it.copy(afterparty = event) }
        }

        private suspend fun loadPayments(
            anchor: SettlementDetail,
        ): YappResult<List<SettlementDetail>, AfterpartyFailure> =
            coroutineScope {
                val afterpartyId = anchor.item.afterpartyId
                val result = repository.fetchAllSettlements(afterpartyId)
                val items =
                    when (result) {
                        is YappResult.Failure -> return@coroutineScope result
                        is YappResult.Success -> result.value.filter { !it.isCreator && it.paymentStatus != null }
                    }
                val details = mutableListOf<SettlementDetail>()
                for (batch in items.chunked(RECIPIENT_REQUEST_BATCH_SIZE)) {
                    val results =
                        batch
                            .map { item ->
                                async {
                                    if (item.id == anchor.item.id) {
                                        YappResult.Success(anchor)
                                    } else {
                                        repository.fetchSettlement(afterpartyId, item.id)
                                    }
                                }
                            }.awaitAll()
                    for (detail in results) {
                        when (detail) {
                            is YappResult.Failure -> {
                                if (detail.reason !in inaccessiblePayments) return@coroutineScope detail
                            }
                            is YappResult.Success -> {
                                if (!detail.value.item.isCreator && detail.value.item.paymentStatus != null) {
                                    details.add(detail.value)
                                }
                            }
                        }
                    }
                }
                if (details.none { it.item.id == anchor.item.id } && anchor.item.paymentStatus != null) {
                    details.add(0, anchor)
                }
                YappResult.Success(details)
            }

        private fun loadPeople(
            detail: SettlementDetail,
            filter: SettlementPaymentStatus,
        ) {
            peopleLoad?.cancel()
            peopleLoad =
                launchRequest(
                    request = { repository.fetchAllRecipients(detail.item.afterpartyId, detail.item.id, filter) },
                    onStart = { it },
                    onSuccess = { state, value -> state.copy(people = YappResult.Success(value)) },
                    onFailure = { state, reason -> state.copy(people = YappResult.Failure(reason)) },
                )
        }
    }

private val inaccessiblePayments = setOf(AfterpartyFailure.NotFound, AfterpartyFailure.Forbidden)
