package com.yapp.plus.domain.afterparty.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class AfterpartySettlementAvailabilityTest {
    @Test
    fun switchesScreenAfterStartDelayOnlyWhenServerOpensSettlement() {
        val start = Instant.parse("2026-12-12T09:00:00Z")
        val detail =
            AfterpartyDetail(
                id = 1,
                title = "회식",
                content = "안내",
                schedule = AfterpartySchedule(start, "", start.minusSeconds(3600), ""),
                state = AfterpartyState.CLOSED,
                response = AfterpartyResponse.NOT_ATTENDING,
                attendingCount = null,
                settlementOpen = true,
            )
        assertFalse(detail.canShowSettlementScreen(start.plusSeconds(59)))
        assertTrue(detail.canShowSettlementScreen(start.plusSeconds(60)))
        assertFalse(detail.copy(settlementOpen = false).canShowSettlementScreen(start.plusSeconds(60)))
    }

    @Test
    fun switchesAtMidnightInKoreaForEveryResponse() {
        for (response in AfterpartyResponse.entries) {
            val detail =
                AfterpartyDetail(
                    id = 1,
                    title = "회식",
                    content = "안내",
                    schedule =
                        AfterpartySchedule(
                            startsAt = Instant.parse("2026-12-12T09:00:00Z"),
                            startsAtDisplay = "",
                            deadline = Instant.parse("2026-12-11T14:59:00Z"),
                            deadlineDisplay = "",
                        ),
                    state = AfterpartyState.ENDED,
                    response = response,
                    attendingCount = null,
                )

            assertFalse(detail.canShowSettlements(Instant.parse("2026-12-12T09:00:00Z")))
            assertFalse(detail.canShowSettlements(Instant.parse("2026-12-12T14:59:59.999999999Z")))
            assertTrue(detail.canShowSettlements(Instant.parse("2026-12-12T15:00:00Z")))
        }
    }
}
