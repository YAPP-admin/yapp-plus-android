package com.yapp.plus.feature.home

import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.model.AttendanceStatus
import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.model.CurrentWeekSchedule
import com.yapp.plus.domain.session.model.CurrentWeekSession
import com.yapp.plus.domain.session.model.ScheduleFailure
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import kotlinx.coroutines.CompletableDeferred
import java.time.LocalDate
import java.time.LocalTime

internal class FakeSessionScheduleRepository : SessionScheduleRepository {
    var currentWeekFailure: ScheduleFailure? = null
    var currentWeekRequestCount = 0
    var gate: CompletableDeferred<Unit>? = null
    var attendanceStatus = AttendanceStatus.NOT_OPEN
    var attendanceDisplayStatus: AttendanceResultStatus? = null
    var sessionType: SessionType? = null
    var sessionDate: LocalDate = LocalDate.of(2026, 10, 24)

    override suspend fun fetchCurrentWeekSchedule(): YappResult<
        CurrentWeekSchedule,
        ScheduleFailure,
    > {
        currentWeekRequestCount += 1
        gate?.await()
        currentWeekFailure?.let { return YappResult.Failure(it) }
        val schedule =
            CurrentWeekSchedule(
                weekStartDate = LocalDate.of(2026, 10, 18),
                weekEndDate = LocalDate.of(2026, 10, 24),
                session =
                    CurrentWeekSession(
                        sessionId = 1,
                        name = "개발 세션",
                        date = sessionDate,
                        startTime = LocalTime.of(14, 0),
                        location = "DMC 첨단산업센터",
                        attendanceStatus = attendanceStatus,
                        attendanceDisplayStatus = attendanceDisplayStatus,
                        type = sessionType,
                    ),
            )
        return YappResult.Success(schedule)
    }

    override suspend fun fetchCurrentGenerationSchedule() =
        YappResult.Success(
            CurrentGenerationSchedule(
                generationId = 19,
                generationNumber = 19,
                sessions = emptyList(),
            ),
        )
}
