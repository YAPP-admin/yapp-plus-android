package com.yapp.plus.domain.impromptu.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** photo가 null이면 현재 대표 사진을 유지하며, 값이 있으면 해당 업로드 예약으로 교체한다. */
data class ImpromptuEditDraft(
    val title: String,
    val body: String,
    val photo: ImpromptuUploadedPhoto?,
    val startsDate: LocalDate,
    val startsTime: LocalTime?,
    val recruitmentDeadline: LocalDateTime,
    val capacity: Int,
    val openChatUrl: String?,
)
