package com.yapp.plus.domain.settlement.usecase

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartySchedule
import com.yapp.plus.domain.afterparty.model.AfterpartyScope
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.AfterpartySettlements
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementSummary
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class FetchMySettlementsUseCaseTest {
    @Test
    fun skipsInaccessiblePartiesAndKeepsRowsWhenAnOwnerSummaryFails() =
        runBlocking {
            val parties = listOf(party(1), party(2), party(3))
            val items = listOf(item(10, isCreator = true), item(11, isCreator = false), item(12, isCreator = true))
            val summary = SettlementSummary(80_000, 20_000, 4, 2)
            val afterpartyRepository = FakeAfterparties(YappResult.Success(parties))
            val settlementRepository =
                FakeSettlements(
                    byParty =
                        mapOf(
                            1L to YappResult.Failure(AfterpartyFailure.Forbidden),
                            2L to YappResult.Failure(AfterpartyFailure.NotFound),
                            3L to YappResult.Success(items),
                        ),
                    summaries =
                        mapOf(
                            10L to YappResult.Success(summary),
                            12L to YappResult.Failure(AfterpartyFailure.Unavailable),
                        ),
                )

            val result = FetchMySettlementsUseCase(afterpartyRepository, settlementRepository)()

            assertEquals(listOf(AfterpartyFilter.ALL), afterpartyRepository.filters)
            assertEquals(listOf(AfterpartyScope.SETTLEMENT), afterpartyRepository.scopes)
            assertEquals(listOf(true, true, true), settlementRepository.allRequests)
            assertEquals(listOf(1L, 2L, 3L), settlementRepository.parties)
            assertEquals(setOf(10L, 12L), settlementRepository.summaryRequests.toSet())
            assertEquals(
                YappResult.Success(
                    AfterpartyPage(
                        listOf(
                            AfterpartySettlements(
                                parties.last(),
                                items,
                                mapOf(
                                    10L to summary,
                                ),
                            ),
                        ),
                        null,
                    ),
                ),
                result,
            )
        }

    @Test
    fun failsTheWholeRequestOnAnUnexpectedSettlementListFailure() =
        runBlocking {
            val failure = YappResult.Failure(AfterpartyFailure.Unavailable)
            val settlementRepository =
                FakeSettlements(
                    byParty = mapOf(1L to YappResult.Success(emptyList()), 2L to failure),
                )
            val useCase =
                FetchMySettlementsUseCase(
                    FakeAfterparties(YappResult.Success(listOf(party(1), party(2), party(3)))),
                    settlementRepository,
                )

            assertEquals(failure, useCase())
            assertEquals(listOf(1L, 2L), settlementRepository.parties)
        }

    @Test
    fun doesNotRequestSettlementsWhenLoadingAfterpartiesFails() =
        runBlocking {
            val failure = YappResult.Failure(AfterpartyFailure.AuthenticationRequired)
            val settlements = FakeSettlements(emptyMap())

            assertEquals(failure, FetchMySettlementsUseCase(FakeAfterparties(failure), settlements)())
            assertEquals(emptyList<Long>(), settlements.parties)
        }

    @Test
    fun requestsOneAfterpartyPageAndAllSettlementsForEachParty() =
        runBlocking {
            val party = party(3)
            val items = listOf(item(11, isCreator = false), item(12, isCreator = false))
            val afterparties = FakeAfterparties(YappResult.Success(listOf(party)), nextCursor = "next-party")
            val settlements = FakeSettlements(mapOf(3L to YappResult.Success(items)))

            val result = FetchMySettlementsUseCase(afterparties, settlements)("current-party")

            assertEquals(listOf("current-party"), afterparties.requestedCursors)
            assertEquals(listOf(3L), settlements.parties)
            assertEquals(listOf(true), settlements.allRequests)
            assertEquals(
                YappResult.Success(
                    AfterpartyPage(listOf(AfterpartySettlements(party, items, emptyMap())), "next-party"),
                ),
                result,
            )
        }

    @Test
    fun doesNotPublishPartialGroupWhenAllResponseStillHasACursor() =
        runBlocking {
            val settlements = FakeSettlements(mapOf(3L to YappResult.Success(listOf(item(11, isCreator = false)))))
            settlements.nextCursor = "unexpected"
            val useCase =
                FetchMySettlementsUseCase(
                    FakeAfterparties(YappResult.Success(listOf(party(3)))),
                    settlements,
                )

            assertEquals(YappResult.Failure(AfterpartyFailure.Unavailable), useCase())
        }

    private fun party(id: Long) =
        AfterpartySummary(id, "뒤풀이", AfterpartySchedule(Instant.EPOCH, "", Instant.EPOCH, ""), AfterpartyState.ENDED, 0)

    private fun item(
        id: Long,
        isCreator: Boolean,
    ) = SettlementItem(id, 3, "정산자", isCreator, 2, 20_000, SettlementPaymentStatus.UNPAID)

    private class FakeAfterparties(
        private val result: YappResult<List<AfterpartySummary>, AfterpartyFailure>,
        private val nextCursor: String? = null,
    ) : AfterpartyRepository {
        val filters = mutableListOf<AfterpartyFilter>()
        val scopes = mutableListOf<AfterpartyScope>()
        val requestedCursors = mutableListOf<String?>()

        override suspend fun fetchAfterparties(
            filter: AfterpartyFilter,
            cursor: String?,
        ) = fetchAfterparties(filter, cursor, AfterpartyScope.INVITED)

        override suspend fun fetchAfterparties(
            filter: AfterpartyFilter,
            cursor: String?,
            scope: AfterpartyScope,
        ): YappResult<AfterpartyPage<AfterpartySummary>, AfterpartyFailure> {
            filters.add(filter)
            scopes.add(scope)
            requestedCursors.add(cursor)
            return when (result) {
                is YappResult.Failure -> result
                is YappResult.Success -> YappResult.Success(AfterpartyPage(result.value, nextCursor))
            }
        }

        override suspend fun fetchAfterparty(id: Long): Nothing = unexpected()

        override suspend fun fetchAttendees(
            id: Long,
            cursor: String?,
        ): Nothing = unexpected()

        override suspend fun updateResponse(
            id: Long,
            response: AfterpartyResponse,
        ): Nothing = unexpected()
    }

    private class FakeSettlements(
        private val byParty: Map<Long, YappResult<List<SettlementItem>, AfterpartyFailure>>,
        private val summaries: Map<Long, YappResult<SettlementSummary, AfterpartyFailure>> = emptyMap(),
    ) : SettlementRepository {
        var nextCursor: String? = null
        val allRequests = mutableListOf<Boolean>()
        val parties = mutableListOf<Long>()
        val summaryRequests = mutableListOf<Long>()

        override suspend fun fetchSettlements(
            afterpartyId: Long,
            cursor: String?,
        ) = fetchSettlements(afterpartyId, cursor, all = false)

        override suspend fun fetchSettlements(
            afterpartyId: Long,
            cursor: String?,
            all: Boolean,
        ): YappResult<AfterpartyPage<SettlementItem>, AfterpartyFailure> {
            parties.add(afterpartyId)
            allRequests.add(all)
            check(cursor == null)
            return when (val result = byParty.getValue(afterpartyId)) {
                is YappResult.Failure -> result
                is YappResult.Success -> YappResult.Success(AfterpartyPage(result.value, nextCursor))
            }
        }

        override suspend fun fetchSummary(
            afterpartyId: Long,
            settlementId: Long,
        ): YappResult<SettlementSummary, AfterpartyFailure> {
            summaryRequests.add(settlementId)
            return summaries.getValue(settlementId)
        }

        override suspend fun fetchSettlement(
            afterpartyId: Long,
            settlementId: Long,
        ): Nothing = unexpected()

        override suspend fun fetchEdit(
            afterpartyId: Long,
            settlementId: Long,
        ): Nothing = unexpected()

        override suspend fun fetchCandidates(
            afterpartyId: Long,
            settlementId: Long?,
        ): Nothing = unexpected()

        override suspend fun uploadPhoto(
            afterpartyId: Long,
            settlementId: Long?,
            filename: String,
            contentType: String,
            bytes: ByteArray,
        ): Nothing = unexpected()

        override suspend fun createSettlement(
            afterpartyId: Long,
            draft: SettlementDraft,
        ): Nothing = unexpected()

        override suspend fun updateSettlement(
            afterpartyId: Long,
            settlementId: Long,
            expectedRevision: Long,
            draft: SettlementDraft,
        ): Nothing = unexpected()

        override suspend fun updatePayment(
            afterpartyId: Long,
            settlementId: Long,
            status: SettlementPaymentStatus,
        ): Nothing = unexpected()

        override suspend fun fetchRecipients(
            afterpartyId: Long,
            settlementId: Long,
            status: SettlementPaymentStatus,
            cursor: String?,
        ): Nothing = unexpected()
    }

    private companion object {
        fun unexpected(): Nothing = error("Unexpected repository call")
    }
}
