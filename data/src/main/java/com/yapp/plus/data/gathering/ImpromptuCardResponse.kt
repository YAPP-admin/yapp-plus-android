package com.yapp.plus.data.gathering

import com.yapp.plus.data.impromptu.ImpromptuApi
import com.yapp.plus.domain.gathering.model.ImpromptuCard
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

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
        require(type == ImpromptuApi.CARD_TYPE && id >= ImpromptuApi.MIN_ID)
        require(participantCount >= ImpromptuApi.MIN_PARTICIPANT_COUNT)
        require(capacity in ImpromptuApi.MIN_CAPACITY..ImpromptuApi.MAX_CAPACITY)
        require(recruitmentStatus in ImpromptuApi.RECRUITMENT_STATUSES)
        return ImpromptuCard(
            id = id,
            title = title,
            body = body,
            thumbnailUrl = thumbnailUrl.imageUrl(),
            startsDate = LocalDate.parse(startsDate),
            startsTime = startsTime?.let { LocalTime.parse(it) },
            isRecruiting = recruitmentStatus == ImpromptuApi.RECRUITING_STATUS,
            participantCount = participantCount,
            capacity = capacity,
        )
    }
}
