package com.yapp.plus.data.impromptu

import com.yapp.plus.data.gathering.ImpromptuCardResponse
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class ImpromptuDetailResponse(
    val id: Long,
    val title: String,
    val body: String,
    val thumbnailUrl: String?,
    val recruitmentStatus: String,
    val startsDate: String,
    val startsTime: String?,
    val participantCount: Int,
    val capacity: Int,
    val recruitmentDeadlineAt: String,
    val manuallyClosedAt: String?,
    val openChatUrl: String?,
) {
    fun toDomain(): ImpromptuDetail =
        ImpromptuDetail(
            card =
                ImpromptuCardResponse(
                    type = ImpromptuApi.CARD_TYPE,
                    id = id,
                    title = title,
                    body = body,
                    thumbnailUrl = thumbnailUrl?.takeIf(::isSecureImpromptuUrl),
                    recruitmentStatus = recruitmentStatus,
                    startsDate = startsDate,
                    startsTime = startsTime,
                    participantCount = participantCount,
                    capacity = capacity,
                ).toDomain(),
            recruitmentDeadlineAt = Instant.parse(recruitmentDeadlineAt),
            manuallyClosedAt = manuallyClosedAt?.let(Instant::parse),
            openChatUrl = openChatUrl,
        )
}
