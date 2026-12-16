package com.yapp.plus.feature.community.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPage
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartySchedule
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import com.yapp.plus.domain.afterparty.repository.AfterpartyRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.repository.SettlementRepository
import com.yapp.plus.feature.community.afterparty.model.AfterpartyEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class AfterpartyViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    @Test
    fun settlementCreationEventIsBufferedButNotReplayed() =
        runTest {
            val viewModel = AfterpartyViewModel(FakeAfterparties(), EmptySettlements())

            viewModel.onSettlementCreated(3)

            val first = viewModel.events.first() as AfterpartyEvent.SettlementCreated
            assertEquals(3, first.recipientCount)
            assertNull(withTimeoutOrNull(1) { viewModel.events.first() })

            viewModel.onSettlementCreated(3)
            val second = viewModel.events.first() as AfterpartyEvent.SettlementCreated
            assertEquals(3, second.recipientCount)
        }

    @Test
    fun readsAttendeesOnlyAfterServerAcceptsAResponse() =
        runTest {
            val parties = FakeAfterparties()
            val vm = AfterpartyViewModel(parties, EmptySettlements())
            vm.load(9)
            assertNull(vm.uiState.value.attendees)
            assertEquals(0, parties.attendeeRequests)

            vm.vote(AfterpartyResponse.NOT_ATTENDING, Instant.parse("2030-10-01T00:00:00Z"))

            assertEquals(
                AfterpartyResponse.NOT_ATTENDING,
                vm.uiState.value.detail
                    .valueOrNull()
                    ?.response,
            )
            assertEquals(1, parties.attendeeRequests)
            assertEquals(
                AfterpartyEvent.VoteSubmitted(AfterpartyResponse.NOT_ATTENDING),
                withTimeoutOrNull(1000) { vm.events.first() },
            )
            assertNull(withTimeoutOrNull(1) { vm.events.first() })
        }

    @Test
    fun showsFailureAndKeepsPreviousResponseIfChangeIsRejected() =
        runTest {
            val parties =
                FakeAfterparties().apply {
                    detail = detail.copy(response = AfterpartyResponse.ATTENDING)
                    voteFailure = AfterpartyFailure.Unavailable
                }
            val vm = AfterpartyViewModel(parties, EmptySettlements())
            vm.load(9)

            vm.vote(AfterpartyResponse.NOT_ATTENDING, Instant.parse("2030-10-01T00:00:00Z"))

            assertEquals(
                AfterpartyResponse.ATTENDING,
                vm.uiState.value.detail
                    .valueOrNull()
                    ?.response,
            )
            assertEquals(AfterpartyFailure.Unavailable, vm.uiState.value.failure)
            assertNull(withTimeoutOrNull(1) { vm.events.first() })
        }

    @Test
    fun refreshFailureKeepsPreviouslyLoadedDetailForSameParty() {
        val parties = FakeAfterparties()
        val viewModel = AfterpartyViewModel(parties, EmptySettlements())
        viewModel.load(parties.detail.id)
        parties.detailFailure = AfterpartyFailure.Unavailable

        viewModel.load(parties.detail.id)

        assertEquals(
            parties.detail,
            viewModel.uiState.value.detail
                .valueOrNull(),
        )
        assertEquals(AfterpartyFailure.Unavailable, viewModel.uiState.value.failure)
    }

    @Test
    fun attendeeListAppendsOnlyOnDemandAndRetriesTheSameCursor() =
        runTest {
            val first = AfterpartyPerson(1, "첫 참석자", null, null, false)
            val second = AfterpartyPerson(2, "다음 참석자", null, null, false)
            val parties =
                FakeAfterparties().apply {
                    detail = detail.copy(response = AfterpartyResponse.ATTENDING)
                    attendeePages[null] = YappResult.Success(AfterpartyPage(listOf(first), "next"))
                    attendeePages["next"] = YappResult.Failure(AfterpartyFailure.Unavailable)
                }
            val vm = AfterpartyViewModel(parties, EmptySettlements())
            vm.load(9)
            assertEquals(listOf<String?>(null), parties.attendeeCursors)
            assertEquals(
                listOf(first),
                vm.uiState.value.attendees
                    .valueOrNull(),
            )

            vm.loadMoreAttendees()
            assertEquals(
                listOf(first),
                vm.uiState.value.attendees
                    .valueOrNull(),
            )
            assertEquals(true, vm.uiState.value.attendeePage.hasError)

            parties.attendeePages["next"] = YappResult.Success(AfterpartyPage(listOf(first, second), null))
            vm.loadMoreAttendees()
            vm.loadMoreAttendees()

            assertEquals(listOf(null, "next", "next"), parties.attendeeCursors)
            assertEquals(
                listOf(first, second),
                vm.uiState.value.attendees
                    .valueOrNull(),
            )
            assertEquals(true, vm.uiState.value.attendeePage.isComplete)
        }

    @Test
    fun closedSettlementCreationStillLoadsExistingSettlements() {
        val parties =
            FakeAfterparties().apply {
                detail = detail.copy(response = AfterpartyResponse.NOT_ATTENDING, settlementOpen = false)
            }
        val settlements = EmptySettlements()
        val viewModel = AfterpartyViewModel(parties, settlements)

        viewModel.load(9)

        assertEquals(listOf(9L), settlements.requestedParties)
        assertEquals(1, parties.attendeeRequests)
    }

    @Test
    fun settlementScreenDoesNotFetchAttendeesAfterTheStartDelay() {
        val parties =
            FakeAfterparties().apply {
                detail =
                    detail.copy(
                        schedule = detail.schedule.copy(startsAt = Instant.EPOCH),
                        response = AfterpartyResponse.NOT_ATTENDING,
                        settlementOpen = true,
                    )
            }
        val viewModel = AfterpartyViewModel(parties, EmptySettlements())

        viewModel.load(9)

        assertEquals(0, parties.attendeeRequests)
    }

    @Test
    fun doesNotPutAVoteAtTheDeadline() =
        runTest {
            val parties = FakeAfterparties()
            val vm = AfterpartyViewModel(parties, EmptySettlements())
            vm.load(9)

            vm.vote(AfterpartyResponse.ATTENDING, parties.detail.schedule.deadline)

            assertEquals(AfterpartyFailure.VotingClosed, vm.uiState.value.failure)
            assertNull(withTimeoutOrNull(1) { vm.events.first() })
            assertEquals(0, parties.votes)
        }
}

internal class FakeAfterparties : AfterpartyRepository {
    var detail =
        AfterpartyDetail(
            id = 9,
            title = "뒤풀이",
            content = "내용",
            schedule =
                AfterpartySchedule(
                    Instant.parse("2030-10-03T12:00:00Z"),
                    "10.03 [목] 21:00",
                    Instant.parse("2030-10-02T12:00:00Z"),
                    "10.02 [수] 21:00",
                ),
            state = AfterpartyState.OPEN,
            response = AfterpartyResponse.UNANSWERED,
            attendingCount = null,
        )
    var attendeeRequests = 0
    val attendeeCursors = mutableListOf<String?>()
    val attendeePages = mutableMapOf<String?, YappResult<AfterpartyPage<AfterpartyPerson>, AfterpartyFailure>>()
    var votes = 0
    var voteFailure: AfterpartyFailure? = null
    var detailFailure: AfterpartyFailure? = null

    override suspend fun fetchAfterparties(
        filter: AfterpartyFilter,
        cursor: String?,
    ) = YappResult.Success(AfterpartyPage<AfterpartySummary>(emptyList(), null))

    override suspend fun fetchAfterparty(id: Long): YappResult<AfterpartyDetail, AfterpartyFailure> {
        detailFailure?.let { return YappResult.Failure(it) }
        return YappResult.Success(detail)
    }

    override suspend fun fetchAttendees(
        id: Long,
        cursor: String?,
    ): YappResult<AfterpartyPage<AfterpartyPerson>, AfterpartyFailure> {
        attendeeRequests++
        attendeeCursors.add(cursor)
        return attendeePages[cursor] ?: YappResult.Success(AfterpartyPage(emptyList(), null))
    }

    override suspend fun updateResponse(
        id: Long,
        response: AfterpartyResponse,
    ): YappResult<AfterpartyResponse, AfterpartyFailure> {
        votes++
        voteFailure?.let { return YappResult.Failure(it) }
        detail = detail.copy(response = response, attendingCount = 0)
        return YappResult.Success(response)
    }
}

internal class EmptySettlements : SettlementRepository {
    val requestedParties = mutableListOf<Long>()

    override suspend fun fetchSettlements(
        afterpartyId: Long,
        cursor: String?,
    ): YappResult<AfterpartyPage<SettlementItem>, AfterpartyFailure> {
        requestedParties.add(afterpartyId)
        return YappResult.Success(AfterpartyPage(emptyList(), null))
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

    override suspend fun fetchSummary(
        afterpartyId: Long,
        settlementId: Long,
    ): Nothing = unexpected()

    override suspend fun fetchRecipients(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
        cursor: String?,
    ): Nothing = unexpected()

    private fun unexpected(): Nothing = error("Unexpected settlement call")
}
