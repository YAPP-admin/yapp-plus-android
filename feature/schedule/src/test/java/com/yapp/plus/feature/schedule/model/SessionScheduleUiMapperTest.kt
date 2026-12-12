package com.yapp.plus.feature.schedule.model

import com.yapp.plus.domain.session.model.CurrentGenerationSchedule
import com.yapp.plus.domain.session.model.ScheduledSession
import com.yapp.plus.domain.session.model.SessionLocationDetails
import com.yapp.plus.domain.session.model.SessionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class SessionScheduleUiMapperTest {
    @Test
    fun overnightSessionRemainsTodayUntilItsActualEndDateAndTime() {
        val item =
            session(LocalDate.of(2026, 11, 30), LocalTime.of(2, 0))
                .copy(endDate = LocalDate.of(2026, 12, 1))
        val schedule = CurrentGenerationSchedule(19, 19, listOf(item))
        val active = SessionScheduleUiMapper.toUiState(schedule, LocalDateTime.of(2026, 12, 1, 1, 59))
        val ended = SessionScheduleUiMapper.toUiState(schedule, LocalDateTime.of(2026, 12, 1, 2, 0))
        assertEquals(ScheduleStatusUiModel.Today, (active as ScheduleUiState.Content).value.single().status)
        assertEquals(ScheduleStatusUiModel.Past, (ended as ScheduleUiState.Content).value.single().status)
    }

    @Test
    fun overnightSessionFormatsEndTimeWithNextDayPrefix() {
        val overnightSession =
            session(date = LocalDate.of(2026, 11, 21), endTime = LocalTime.of(10, 0))
                .copy(
                    startTime = LocalTime.of(14, 0),
                    endDate = LocalDate.of(2026, 11, 22),
                )
        val sameDaySession =
            session(date = LocalDate.of(2026, 11, 14), endTime = LocalTime.of(17, 0))
                .copy(startTime = LocalTime.of(13, 0))

        val schedule = CurrentGenerationSchedule(19, 19, listOf(overnightSession, sameDaySession))
        val state = SessionScheduleUiMapper.toUiState(schedule) as ScheduleUiState.Content

        assertEquals("오후 2시 ~ 다음날 오전 10시", state.value[0].timeLabel)
        assertEquals("오후 1시 ~ 오후 5시", state.value[1].timeLabel)
    }

    @Test
    fun emptyGenerationScheduleReturnsEmptyState() {
        val schedule =
            CurrentGenerationSchedule(
                generationId = 19,
                generationNumber = 19,
                sessions = emptyList(),
            )

        assertEquals(ScheduleUiState.Empty, SessionScheduleUiMapper.toUiState(schedule))
    }

    @Test
    fun scheduleStatusUsesSessionDateAndEndTime() {
        val now = LocalDateTime.of(2026, 10, 18, 12, 0)
        val schedule =
            CurrentGenerationSchedule(
                generationId = 19,
                generationNumber = 19,
                sessions =
                    listOf(
                        session(
                            date = LocalDate.of(2026, 10, 17),
                            endTime = LocalTime.of(18, 0),
                        ),
                        session(
                            date = LocalDate.of(2026, 10, 18),
                            endTime = LocalTime.of(11, 59),
                        ),
                        session(
                            date = LocalDate.of(2026, 10, 18),
                            endTime = LocalTime.of(18, 0),
                        ),
                        session(
                            date = LocalDate.of(2026, 10, 19),
                            endTime = LocalTime.of(18, 0),
                        ),
                    ),
            )

        val state = SessionScheduleUiMapper.toUiState(schedule, now)

        assertEquals(
            listOf(
                ScheduleStatusUiModel.Past,
                ScheduleStatusUiModel.Past,
                ScheduleStatusUiModel.Today,
                ScheduleStatusUiModel.Upcoming,
            ),
            (state as ScheduleUiState.Content).value.map { it.status },
        )
    }

    @Test
    fun scheduleKeepsVenueNameAndOptionalAddress() {
        val regular =
            session(
                date = LocalDate.of(2026, 10, 24),
                endTime = LocalTime.of(18, 0),
            ).copy(
                location = "DMC 첨단산업센터",
                locationDetails =
                    SessionLocationDetails(
                        roadAddress = "서울특별시 마포구 월드컵북로 396",
                        detailAddress = null,
                        coordinates = null,
                    ),
            )
        val team = regular.copy(location = null, locationDetails = null, type = SessionType.TEAM)
        val schedule = CurrentGenerationSchedule(19, 19, listOf(regular, team))

        val state = SessionScheduleUiMapper.toUiState(schedule) as ScheduleUiState.Content
        assertEquals("DMC 첨단산업센터", state.value[0].location)
        assertEquals("서울특별시 마포구 월드컵북로 396", state.value[0].address)
        assertNull(state.value[1].location)
        assertNull(state.value[1].address)
    }

    private fun session(
        date: LocalDate,
        endTime: LocalTime,
    ) = ScheduledSession(
        sessionId = 1,
        name = "세션",
        date = date,
        dayOfWeek = date.dayOfWeek,
        location = null,
        startTime = LocalTime.of(14, 0),
        endTime = endTime,
        type = SessionType.REGULAR,
    )
}
