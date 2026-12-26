package com.yapp.plus.domain.session.model

import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import java.time.LocalDate
import java.time.LocalTime

data class CurrentWeekSession(
    val sessionId: Long,
    val name: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val location: String,
    val attendanceStatus: AttendanceStatus,
    val locationDetails: SessionLocationDetails? = null,
    val endTime: LocalTime? = null,
    val type: SessionType? = null,
    val endDate: LocalDate = date,
    val canSubmitTeamPhoto: Boolean? = null,
    val attendanceDisplayStatus: AttendanceResultStatus? = null,
)
