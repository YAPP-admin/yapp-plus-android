package com.yapp.plus.data.session

import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.session.model.AttendanceStatus
import com.yapp.plus.domain.session.model.CurrentWeekSchedule
import com.yapp.plus.domain.session.model.CurrentWeekSession
import com.yapp.plus.domain.session.model.SessionType
import java.time.LocalDate
import java.time.LocalTime

internal object CurrentWeekScheduleMapper {
    fun toData(response: CurrentWeekScheduleResponse): CurrentWeekScheduleData =
        CurrentWeekScheduleData(
            weekStartDate = LocalDate.parse(response.weekStartDate),
            weekEndDate = LocalDate.parse(response.weekEndDate),
            session = response.session?.let(::toData),
        )

    fun toDomain(data: CurrentWeekScheduleData): CurrentWeekSchedule =
        CurrentWeekSchedule(
            weekStartDate = data.weekStartDate,
            weekEndDate = data.weekEndDate,
            session = data.session?.let(::toDomain),
        )

    private fun toData(response: CurrentWeekSessionResponse): CurrentWeekSessionData {
        val type = SessionType.valueOf(response.type)
        val location =
            when (type) {
                SessionType.REGULAR -> requireNotNull(response.location)
                SessionType.TEAM -> response.location.orEmpty()
            }
        val date = LocalDate.parse(response.date)
        val startTime = LocalTime.parse(response.startTime)
        val endTime = LocalTime.parse(response.endTime)
        val endDate =
            response.endDate?.let(LocalDate::parse)
                ?: if (endTime.isBefore(startTime)) date.plusDays(1) else date

        return CurrentWeekSessionData(
            sessionId = response.sessionId,
            name = response.name,
            date = date,
            endDate = endDate,
            canSubmitTeamPhoto = response.canSubmitTeamPhoto,
            startTime = startTime,
            endTime = endTime,
            type = type,
            location = location,
            attendanceStatus = AttendanceStatus.valueOf(response.attendanceStatus),
            attendanceDisplayStatus =
                AttendanceResultStatus.entries.firstOrNull { it.name == response.attendanceDisplayStatus },
            locationDetails =
                SessionLocationData(
                    roadAddress = response.roadAddress,
                    latitude = response.latitude,
                    longitude = response.longitude,
                    detailAddress = response.detailAddress,
                ).takeIfPresent(),
        )
    }

    private fun toDomain(data: CurrentWeekSessionData): CurrentWeekSession =
        CurrentWeekSession(
            sessionId = data.sessionId,
            name = data.name,
            date = data.date,
            endDate = data.endDate,
            canSubmitTeamPhoto = data.canSubmitTeamPhoto,
            startTime = data.startTime,
            endTime = data.endTime,
            type = data.type,
            location = data.location,
            attendanceStatus = data.attendanceStatus,
            attendanceDisplayStatus = data.attendanceDisplayStatus,
            locationDetails = data.locationDetails?.toDomain(),
        )
}
