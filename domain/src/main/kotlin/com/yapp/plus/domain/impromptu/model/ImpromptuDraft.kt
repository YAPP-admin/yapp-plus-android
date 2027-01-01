package com.yapp.plus.domain.impromptu.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** 날짜와 시각은 한국 시간의 분 단위 입력이며 사진은 업로드를 완료한 예약이다. */
data class ImpromptuDraft(
    val title: String,
    val body: String,
    val photo: ImpromptuUploadedPhoto,
    val startsDate: LocalDate,
    val startsTime: LocalTime?,
    val recruitmentDeadline: LocalDateTime,
    val capacity: Int,
    val openChatUrl: String?,
)
