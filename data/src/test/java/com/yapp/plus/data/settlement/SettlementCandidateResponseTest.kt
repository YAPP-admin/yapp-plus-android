package com.yapp.plus.data.settlement

import com.yapp.plus.domain.profile.model.UserPosition
import org.junit.Assert.assertEquals
import org.junit.Test

class SettlementCandidateResponseTest {
    @Test
    fun mapsAllGenerationIdsAlongsideExistingCandidateFields() {
        val candidate =
            SettlementCandidateResponse(
                userId = 21,
                name = "홍길동",
                teamName = "A팀",
                position = "ANDROID",
                generationIds = listOf(29, 27),
            ).toDomain()

        assertEquals(21L, candidate.userId)
        assertEquals("홍길동", candidate.name)
        assertEquals("A팀", candidate.teamName)
        assertEquals(UserPosition.ANDROID, candidate.position)
        assertEquals(listOf(29L, 27L), candidate.generationIds)
    }
}
