package com.yapp.plus.domain.settlement.usecase

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartyScope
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
            when (
                val result =
                    afterpartyRepository.fetchAfterparties(
                        AfterpartyFilter.ALL,
                        cursor,
                        AfterpartyScope.SETTLEMENT,
                    )
            ) {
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

    private suspend fun fetchSettlementGroup(afterpartyId: Long): YappResult<List<SettlementItem>, AfterpartyFailure> =
        when (val result = settlementRepository.fetchSettlements(afterpartyId, cursor = null, all = true)) {
            is YappResult.Failure -> result
            is YappResult.Success ->
                if (result.value.nextCursor == null) {
                    YappResult.Success(result.value.items.distinctBy { it.id })
                } else {
                    YappResult.Failure(AfterpartyFailure.Unavailable)
                }
        }
}
