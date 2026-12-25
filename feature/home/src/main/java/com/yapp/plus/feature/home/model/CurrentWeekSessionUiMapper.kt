package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.core.ui.mapper.toUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.session.model.CurrentWeekSchedule

internal object CurrentWeekSessionUiMapper {
    fun toUiState(schedule: CurrentWeekSchedule): AttendanceUiState<CurrentWeekSessionUiModel> {
        val session = schedule.session ?: return AttendanceUiState.Empty

        return AttendanceUiState.Content(
            CurrentWeekSessionUiModel(
                name = session.name,
                startTimeLabel = session.startTime.format(AppDateFormatter.timeAmPmHour),
                location = session.location,
                attendanceStatus = session.attendanceStatus.toUiModel(),
                attendanceDisplayStatus = session.attendanceDisplayStatus,
                sessionId = session.sessionId,
                weekStartDate = schedule.weekStartDate,
                weekEndDate = schedule.weekEndDate,
                sessionDate = session.date,
                startTime = session.startTime,
                coordinates = session.locationDetails?.coordinates,
                endTime = session.endTime,
                type = session.type,
                endDate = session.endDate,
                canSubmitTeamPhoto = session.canSubmitTeamPhoto,
                roadAddress = session.locationDetails?.roadAddress,
            ),
        )
    }
}
