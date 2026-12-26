package com.yapp.plus.data.session

import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.session.model.AttendanceStatus
import com.yapp.plus.domain.session.model.SessionType
import java.time.LocalDate
import java.time.LocalTime

data class CurrentWeekSessionData(
    val sessionId: Long,
    val name: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val type: SessionType,
    val location: String,
    val attendanceStatus: AttendanceStatus,
    val locationDetails: SessionLocationData? = null,
    val endDate: LocalDate = date,
    val canSubmitTeamPhoto: Boolean? = null,
    val attendanceDisplayStatus: AttendanceResultStatus? = null,
)
