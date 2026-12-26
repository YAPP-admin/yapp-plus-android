package com.yapp.plus.core.ui.model

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.session.model.SessionCoordinates
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val teamTimeFormat: DateTimeFormatter get() = AppDateFormatter.timeHourMinute

data class CurrentWeekSessionUiModel(
    val name: String,
    val startTimeLabel: String,
    val location: String,
    val attendanceStatus: AttendanceStatusUiModel,
    val sessionId: Long = 0,
    val weekStartDate: LocalDate? = null,
    val sessionDate: LocalDate? = null,
    val startTime: LocalTime? = null,
    val coordinates: SessionCoordinates? = null,
    val endTime: LocalTime? = null,
    val type: SessionType? = null,
    val endDate: LocalDate? = sessionDate,
    val canSubmitTeamPhoto: Boolean? = null,
    val roadAddress: String? = null,
    val weekEndDate: LocalDate? = weekStartDate?.plusDays(6),
    val attendanceDisplayStatus: AttendanceResultStatus? = null,
) {
    fun canUploadTeamPhoto(now: Instant): Boolean {
        if (type != SessionType.TEAM || canSubmitTeamPhoto == false) return false
        val date = sessionDate ?: return false
        val start = startTime ?: return false
        val end = endTime ?: return false
        val localNow = now.atZone(SEOUL_ZONE).toLocalDateTime()
        return (
            canSubmitTeamPhoto == true ||
                attendanceStatus == AttendanceStatusUiModel.Available ||
                attendanceStatus == AttendanceStatusUiModel.PendingApproval
        ) &&
            localNow >= date.atTime(start) &&
            localNow < (endDate ?: date).atTime(end)
    }

    fun teamTimeLabel(): String =
        "${startTime?.format(teamTimeFormat).orEmpty()} - ${endTime?.format(teamTimeFormat).orEmpty()}"
}

val homeSessionStartFormat: DateTimeFormatter get() = AppDateFormatter.dayOfMonthTime
