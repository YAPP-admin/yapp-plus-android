package com.yapp.plus.data.settlement

import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import kotlinx.serialization.Serializable

@Serializable
internal data class SettlementCandidateResponse(
    val userId: Long,
    val name: String,
    val teamName: String?,
    val position: String?,
    val generationIds: List<Long> = emptyList(),
) {
    fun toDomain(): SettlementCandidate =
        SettlementCandidate(
            userId,
            name,
            teamName,
            position?.let { code ->
                UserPosition.entries.firstOrNull { it.name == code } ?: UserPosition.UNKNOWN
            },
            generationIds,
        )
}
