package com.yapp.plus.domain.impromptu.model

import com.yapp.plus.domain.gathering.model.ImpromptuCard
import java.time.Instant

data class ImpromptuDetail(
    val card: ImpromptuCard,
    val recruitmentDeadlineAt: Instant,
    val manuallyClosedAt: Instant?,
    val openChatUrl: String?,
)
