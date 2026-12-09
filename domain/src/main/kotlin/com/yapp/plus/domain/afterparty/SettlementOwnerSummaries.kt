package com.yapp.plus.domain.afterparty

import com.yapp.plus.domain.result.valueOrNull
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

suspend fun SettlementRepository.fetchOwnerSummaries(
    afterpartyId: Long,
    items: List<SettlementItem>,
): Map<Long, SettlementSummary> =
    buildMap {
        for (owners in items.filter { it.isCreator }.chunked(4)) {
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
