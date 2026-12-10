package com.yapp.plus.domain.session.repository

import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.model.CurrentWeekSchedule
import com.yapp.plus.domain.session.model.ScheduleFailure

interface SessionScheduleRepository {
    suspend fun fetchCurrentWeekSchedule(): YappResult<CurrentWeekSchedule, ScheduleFailure>

    suspend fun fetchCurrentGenerationSchedule(): YappResult<
        CurrentGenerationSchedule,
        ScheduleFailure,
    >
}
