package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.ImpromptuCard
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

private const val MIN_CAPACITY = 2
private const val MAX_CAPACITY = 30

@Serializable
internal data class ImpromptuCardResponse(
    val type: String,
    val id: Long,
    val title: String,
    val body: String,
    val thumbnailUrl: String?,
    val recruitmentStatus: String,
    val startsDate: String,
    val startsTime: String?,
    val participantCount: Int,
    val capacity: Int,
) : GatheringListItemResponse {
    override fun toDomain(): ImpromptuCard {
        require(type == "IMPROMPTU" && id > 0 && participantCount >= 0)
        require(capacity in MIN_CAPACITY..MAX_CAPACITY)
        require(recruitmentStatus in setOf("RECRUITING", "CLOSED"))
        return ImpromptuCard(
            id = id,
            title = title,
            body = body,
            thumbnailUrl = thumbnailUrl.imageUrl(),
            startsDate = LocalDate.parse(startsDate),
            startsTime = startsTime?.let { LocalTime.parse(it) },
            isRecruiting = recruitmentStatus == "RECRUITING",
            participantCount = participantCount,
            capacity = capacity,
        )
    }
}
