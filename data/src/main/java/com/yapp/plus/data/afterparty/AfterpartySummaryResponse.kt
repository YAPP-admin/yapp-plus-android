package com.yapp.plus.data.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartySchedule
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.afterparty.model.AfterpartySummary
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class AfterpartySummaryResponse(
    val afterpartyId: Long,
    val title: String,
    val startsAt: String,
    val startsAtDisplay: String,
    val deadline: String,
    val deadlineDisplay: String,
    val respondedCount: Int,
    val state: AfterpartyState,
    val settlementOpen: Boolean = false,
    val response: String? = null,
) {
    fun toDomain(): AfterpartySummary =
        AfterpartySummary(
            afterpartyId,
            title,
            AfterpartySchedule(Instant.parse(startsAt), startsAtDisplay, Instant.parse(deadline), deadlineDisplay),
            state,
            respondedCount,
            settlementOpen,
            AfterpartyResponse.entries.firstOrNull { it.name == response },
        )
}
