package com.yapp.plus.feature.community.settlement

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.pagination.CursorPageState
import com.yapp.plus.core.ui.pagination.mergePage
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementPaymentResult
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
        private var paymentsLoad: Job? = null

        fun load(
            afterpartyId: Long,
            settlementId: Long,
        ) {
            if (operation?.isActive == true) return
            peopleLoad?.cancel()
            paymentsLoad?.cancel()
            updateState { it.copy(peoplePage = CursorPageState(), paymentPage = CursorPageState()) }
            operation = viewModelScope.launch { fetchDetail(afterpartyId, settlementId) }
        }

        fun selectFilter(filter: SettlementPaymentStatus) {
            val detail =
                uiState.value.detail
                    .valueOrNull()
                    ?.takeIf { it.item.isCreator } ?: return
            if (uiState.value.filter == filter) return
            updateState { it.copy(filter = filter, people = null, peoplePage = CursorPageState()) }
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
            payment: SettlementPaymentResult,
        ): SettlementScreenState {
            val id = detail.item.id
            val changed =
                detail.copy(
                    item = detail.item.copy(paymentStatus = payment.paymentStatus),
                    statusChangedAt = payment.statusChangedAt,
                )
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
                paymentCompleted = payment.paymentStatus == SettlementPaymentStatus.PAID,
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
                    loadPayments(detail)
                }
            }
            val event = party.await()
            updateState { it.copy(afterparty = event) }
        }

        fun loadMorePayments() {
            val state = uiState.value
            val detail = state.detail.valueOrNull()?.takeUnless { it.item.isCreator } ?: return
            val cursor = state.paymentPage.nextCursor ?: return
            if (!state.paymentPage.canLoad) return
            loadPayments(detail, cursor)
        }

        private fun loadPayments(
            anchor: SettlementDetail,
            cursor: String? = null,
        ) {
            updateState { it.copy(paymentPage = it.paymentPage.copy(isLoading = true)) }
            paymentsLoad =
                launchRequest(
                    onStart = { it },
                    request = { fetchPaymentPage(anchor, cursor) },
                    onSuccess = { state, page ->
                        val previous = if (cursor == null) emptyList() else state.payments.valueOrNull().orEmpty()
                        val details = mergePage(page.items, previous) { it.item.id }
                        val currentAnchor =
                            state.detail.valueOrNull()?.takeIf { it.item.id == anchor.item.id } ?: anchor
                        val merged = details.map { if (it.item.id == currentAnchor.item.id) currentAnchor else it }
                        val ordered = mergePage(previous, merged) { it.item.id }
                        state.copy(
                            payments = YappResult.Success(ordered),
                            paymentPage = state.paymentPage.success(cursor, page.nextCursor),
                        )
                    },
                    onFailure = { state, reason ->
                        if (cursor == null) {
                            state.copy(payments = YappResult.Failure(reason), paymentPage = CursorPageState())
                        } else {
                            state.copy(paymentPage = state.paymentPage.failure())
                        }
                    },
                )
        }

        private suspend fun fetchPaymentPage(
            anchor: SettlementDetail,
            cursor: String?,
        ): YappResult<AfterpartyPage<SettlementDetail>, AfterpartyFailure> =
            coroutineScope {
                val afterpartyId = anchor.item.afterpartyId
                val page =
                    when (val result = repository.fetchSettlements(afterpartyId, cursor)) {
                        is YappResult.Failure -> return@coroutineScope result
                        is YappResult.Success -> result.value
                    }
                val items = page.items.filter { !it.isCreator && it.paymentStatus != null }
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
                if (cursor == null &&
                    details.none { it.item.id == anchor.item.id } &&
                    anchor.item.paymentStatus != null
                ) {
                    details.add(0, anchor)
                }
                YappResult.Success(AfterpartyPage(details, page.nextCursor))
            }

        fun loadMorePeople() {
            val state = uiState.value
            val detail = state.detail.valueOrNull()?.takeIf { it.item.isCreator } ?: return
            val cursor = state.peoplePage.nextCursor ?: return
            if (!state.peoplePage.canLoad) return
            loadPeople(detail, state.filter, cursor)
        }

        private fun loadPeople(
            detail: SettlementDetail,
            filter: SettlementPaymentStatus,
            cursor: String? = null,
        ) {
            peopleLoad?.cancel()
            updateState { it.copy(peoplePage = it.peoplePage.copy(isLoading = true)) }
            peopleLoad =
                launchRequest(
                    onStart = { it },
                    request = { repository.fetchRecipients(detail.item.afterpartyId, detail.item.id, filter, cursor) },
                    onSuccess = { state, page ->
                        val previous = if (cursor == null) emptyList() else state.people.valueOrNull().orEmpty()
                        state.copy(
                            people = YappResult.Success(mergePage(previous, page.items) { it.recipientId }),
                            peoplePage = state.peoplePage.success(cursor, page.nextCursor),
                        )
                    },
                    onFailure = { state, reason ->
                        if (cursor == null) {
                            state.copy(people = YappResult.Failure(reason), peoplePage = CursorPageState())
                        } else {
                            state.copy(peoplePage = state.peoplePage.failure())
                        }
                    },
                )
        }
    }

private val inaccessiblePayments = setOf(AfterpartyFailure.NotFound, AfterpartyFailure.Forbidden)
