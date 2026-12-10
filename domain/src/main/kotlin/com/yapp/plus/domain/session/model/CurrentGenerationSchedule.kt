package com.yapp.plus.domain.session.model

data class CurrentGenerationSchedule(
    val generationId: Long,
    val generationNumber: Int,
    val sessions: List<ScheduledSession>,
)
