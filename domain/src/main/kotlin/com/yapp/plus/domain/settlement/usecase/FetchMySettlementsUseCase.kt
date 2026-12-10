package com.yapp.plus.domain.settlement.usecase

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.AfterpartySettlements
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import com.yapp.plus.domain.settlement.repository.fetchOwnerSummaries

class FetchMySettlementsUseCase(
    private val afterpartyRepository: AfterpartyRepository,
    private val settlementRepository: SettlementRepository,
) {
    suspend operator fun invoke(): YappResult<List<AfterpartySettlements>, AfterpartyFailure> {
        val afterparties =
            when (val result = afterpartyRepository.fetchAllAfterparties(AfterpartyFilter.ALL)) {
                is YappResult.Failure -> return result
                is YappResult.Success -> result.value
            }

        val rows = mutableListOf<AfterpartySettlements>()
        for (afterparty in afterparties) {
            when (val result = settlementRepository.fetchAllSettlements(afterparty.id)) {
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
        return YappResult.Success(rows)
    }
}
