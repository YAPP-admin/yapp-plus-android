package com.yapp.plus.domain.settlement.usecase

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.AfterpartySettlements
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import com.yapp.plus.domain.settlement.repository.fetchOwnerSummaries

class FetchMySettlementsUseCase(
    private val afterpartyRepository: AfterpartyRepository,
    private val settlementRepository: SettlementRepository,
) {
    suspend operator fun invoke(
        cursor: String? = null,
    ): YappResult<AfterpartyPage<AfterpartySettlements>, AfterpartyFailure> {
        val afterparties =
            when (val result = afterpartyRepository.fetchAfterparties(AfterpartyFilter.ALL, cursor)) {
                is YappResult.Failure -> return result
                is YappResult.Success -> result.value
            }

        val rows = mutableListOf<AfterpartySettlements>()
        for (afterparty in afterparties.items) {
            when (val result = fetchSettlementGroup(afterparty.id)) {
                is YappResult.Failure ->
                    if (result.reason != AfterpartyFailure.NotFound && result.reason != AfterpartyFailure.Forbidden) {
                        return result
                    }
                is YappResult.Success ->
                    rows.add(
                        AfterpartySettlements(
                            afterparty = afterparty,
                            items = result.value,
                            ownerSummaries = settlementRepository.fetchOwnerSummaries(afterparty.id, result.value),
                        ),
                    )
            }
        }
        return YappResult.Success(AfterpartyPage(rows, afterparties.nextCursor))
    }

    // A payable row belongs to a whole afterparty. Never publish a subtotal from an incomplete group.
    private suspend fun fetchSettlementGroup(afterpartyId: Long): YappResult<List<SettlementItem>, AfterpartyFailure> {
        val items = linkedMapOf<Long, SettlementItem>()
        val seenCursors = mutableSetOf<String>()
        var cursor: String? = null
        do {
            when (val result = settlementRepository.fetchSettlements(afterpartyId, cursor)) {
                is YappResult.Failure -> return result
                is YappResult.Success -> {
                    result.value.items.forEach { items[it.id] = it }
                    cursor = result.value.nextCursor
                }
            }
            if (cursor != null && !seenCursors.add(cursor)) return YappResult.Failure(AfterpartyFailure.Unavailable)
        } while (cursor != null)
        return YappResult.Success(items.values.toList())
    }
}
