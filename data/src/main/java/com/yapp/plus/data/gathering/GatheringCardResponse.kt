package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringCard
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class GatheringCardResponse(
    val type: String,
    val id: Long,
    val title: String,
    val subtitle: String,
    val thumbnailReference: String,
    val recruitmentStatus: String,
    val recruitmentClosesAt: String,
    val participantCount: Int,
    val capacity: Int?,
) : GatheringListItemResponse {
    override fun toDomain(): GatheringCard {
        require(id > 0 && participantCount >= 0)
        require(capacity == null || capacity >= participantCount)
        require(type == "GATHERING" && recruitmentStatus in setOf("RECRUITING", "CLOSED"))
        Instant.parse(recruitmentClosesAt)
        return GatheringCard(
            id,
            title,
            subtitle,
            thumbnailReference.imageUrl(),
            recruitmentClosesAt,
            recruitmentStatus == "RECRUITING",
            participantCount,
            capacity,
        )
    }
}
