package com.yapp.plus.feature.schedule.model

data class ScheduleSessionUiModel(
    val dateLabel: String,
    val name: String,
    val location: String?,
    val timeLabel: String,
    val type: ScheduleTypeUiModel,
    val status: ScheduleStatusUiModel,
    val address: String? = null,
    val sessionId: Long? = null,
)
