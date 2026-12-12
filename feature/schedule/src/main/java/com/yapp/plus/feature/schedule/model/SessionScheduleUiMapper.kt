package com.yapp.plus.feature.schedule.model

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.model.ScheduledSession
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale

internal object SessionScheduleUiMapper {
    fun toUiState(
        schedule: CurrentGenerationSchedule,
        now: LocalDateTime = LocalDateTime.now(SEOUL_ZONE),
    ): ScheduleUiState<List<ScheduleSessionUiModel>> {
        if (schedule.sessions.isEmpty()) return ScheduleUiState.Empty

        return ScheduleUiState.Content(schedule.sessions.map { it.toUiModel(now) })
    }

    private fun ScheduledSession.toUiModel(now: LocalDateTime): ScheduleSessionUiModel {
        val formattedEndTime =
            if (endDate.isAfter(date) || endTime.isBefore(startTime)) {
                "다음날 ${endTime.format(AppDateFormatter.timeAmPmHour)}"
            } else {
                endTime.format(AppDateFormatter.timeAmPmHour)
            }

        return ScheduleSessionUiModel(
            dateLabel =
                "${date.format(AppDateFormatter.monthDayDot)} " +
                    "(${dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.KOREAN)})",
            name = name,
            location = location?.takeUnless(String::isBlank),
            timeLabel = "${startTime.format(AppDateFormatter.timeAmPmHour)} ~ $formattedEndTime",
            type = type.toUiModel(),
            status = statusAt(now),
            address = locationDetails?.addressLine,
            sessionId = sessionId,
        )
    }

    private fun ScheduledSession.statusAt(now: LocalDateTime): ScheduleStatusUiModel {
        val today = now.toLocalDate()
        return when {
            !endDate.atTime(endTime).isAfter(now) -> ScheduleStatusUiModel.Past
            date.isAfter(today) -> ScheduleStatusUiModel.Upcoming
            else -> ScheduleStatusUiModel.Today
        }
    }

    private fun SessionType.toUiModel(): ScheduleTypeUiModel =
        when (this) {
            SessionType.REGULAR -> ScheduleTypeUiModel.Regular
            SessionType.TEAM -> ScheduleTypeUiModel.Team
        }
}
