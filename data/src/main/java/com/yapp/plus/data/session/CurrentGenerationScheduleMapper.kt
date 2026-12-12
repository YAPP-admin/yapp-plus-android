package com.yapp.plus.data.session

import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.model.ScheduledSession
import com.yapp.plus.domain.session.model.SessionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

internal object CurrentGenerationScheduleMapper {
    fun toData(response: CurrentGenerationScheduleResponse): CurrentGenerationScheduleData =
        CurrentGenerationScheduleData(
            generationId = response.generationId,
            generationNumber = response.generationNumber,
            sessions = response.sessions.map(::toData),
        )

    fun toDomain(data: CurrentGenerationScheduleData): CurrentGenerationSchedule =
        CurrentGenerationSchedule(
            generationId = data.generationId,
            generationNumber = data.generationNumber,
            sessions = data.sessions.map(::toDomain),
        )

    private fun toData(response: ScheduledSessionResponse): ScheduledSessionData {
        val date = LocalDate.parse(response.date)
        val startTime = LocalTime.parse(response.startTime)
        val endTime = LocalTime.parse(response.endTime)
        val endDate =
            response.endDate?.let(LocalDate::parse)
                ?: if (endTime.isBefore(startTime)) date.plusDays(1) else date

        return ScheduledSessionData(
            sessionId = response.sessionId,
            name = response.name,
            date = date,
            endDate = endDate,
            dayOfWeek = DayOfWeek.valueOf(response.dayOfWeek),
            location = response.location,
            startTime = startTime,
            endTime = endTime,
            type = SessionType.valueOf(response.type),
            locationDetails =
                SessionLocationData(
                    roadAddress = response.roadAddress,
                    latitude = response.latitude,
                    longitude = response.longitude,
                    detailAddress = response.detailAddress,
                ).takeIfPresent(),
        )
    }

    private fun toDomain(data: ScheduledSessionData): ScheduledSession =
        ScheduledSession(
            sessionId = data.sessionId,
            name = data.name,
            date = data.date,
            endDate = data.endDate,
            dayOfWeek = data.dayOfWeek,
            location = data.location,
            startTime = data.startTime,
            endTime = data.endTime,
            type = data.type,
            locationDetails = data.locationDetails?.toDomain(),
        )
}
