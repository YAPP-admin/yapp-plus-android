package com.yapp.plus.domain.settlement.repository

import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

private const val OWNER_SUMMARY_BATCH_SIZE = 4

suspend fun SettlementRepository.fetchOwnerSummaries(
    afterpartyId: Long,
    items: List<SettlementItem>,
): Map<Long, SettlementSummary> =
    buildMap {
        for (owners in items.filter { it.isCreator }.chunked(OWNER_SUMMARY_BATCH_SIZE)) {
            val results =
                coroutineScope {
                    owners
                        .map { item ->
                            async { item.id to fetchSummary(afterpartyId, item.id).valueOrNull() }
                        }.awaitAll()
                }
            for ((id, summary) in results) {
                if (summary != null) put(id, summary)
            }
        }
    }
