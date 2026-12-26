package com.yapp.plus.feature.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.feature.home.R
import com.yapp.plus.feature.home.model.hasHomeMark
import java.time.LocalDate
import com.yapp.plus.core.designsystem.R as DesignSystemR

private val standardCalendarDayHeight = 54.dp
private val attendedCalendarDayHeight = 58.dp
private val combinedCalendarDayHeight = 73.dp
private val standardDateSpacing = 4.dp
private val attendedDateSpacing = 2.dp
private val attendedWeekdayStyle = YappTypography.scaleT1Regular.copy(fontWeight = FontWeight.Medium)

@Composable
internal fun HomeWeekCalendar(
    weekStartDate: LocalDate,
    sessionDate: LocalDate?,
    today: LocalDate,
    modifier: Modifier = Modifier,
    isSessionAttended: Boolean = false,
    attendanceResult: AttendanceResultStatus? = null,
    dayHeight: Dp =
        if (attendanceResult?.hasHomeMark() ?: isSessionAttended) {
            attendedCalendarDayHeight
        } else {
            standardCalendarDayHeight
        },
) {
    val hasMark = attendanceResult?.hasHomeMark() ?: isSessionAttended
    val calendarHeight =
        if (attendanceResult == AttendanceResultStatus.LATE_AND_EARLY_LEAVE) {
            maxOf(dayHeight, combinedCalendarDayHeight)
        } else {
            dayHeight
        }
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        repeat(DAYS_IN_WEEK) { index ->
            val date = weekStartDate.plusDays(index.toLong())
            HomeCalendarDay(
                date = date,
                sessionDate = sessionDate,
                today = today,
                modifier = Modifier.weight(1f).height(calendarHeight),
                hasLeadingBorder = index == 0,
                isMarked =
                    hasMark && date == sessionDate,
                attendanceResult = attendanceResult,
                dateSpacing =
                    if (hasMark) {
                        attendedDateSpacing
                    } else {
                        standardDateSpacing
                    },
            )
        }
    }
}

@Composable
internal fun HomeCalendarDay(
    date: LocalDate,
    sessionDate: LocalDate?,
    today: LocalDate,
    modifier: Modifier = Modifier,
    hasLeadingBorder: Boolean = false,
    isMarked: Boolean = false,
    attendanceResult: AttendanceResultStatus? = null,
    dateSpacing: Dp = if (isMarked) attendedDateSpacing else standardDateSpacing,
) {
    val isToday = date == today
    val color =
        when {
            isToday -> YappHomeColor.surface
            date == sessionDate -> YappHomeColor.brand
            else -> YappHomeColor.muted
        }
    Box(
        modifier =
            modifier.height(
                when {
                    isMarked && attendanceResult == AttendanceResultStatus.LATE_AND_EARLY_LEAVE ->
                        combinedCalendarDayHeight
                    isMarked -> attendedCalendarDayHeight
                    else -> standardCalendarDayHeight
                },
            ),
    ) {
        val divider = YappHomeColor.divider
        Canvas(Modifier.fillMaxSize()) {
            drawCalendarSeparator(size.width, divider)
            if (hasLeadingBorder) drawCalendarSeparator(0f, divider)
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dateSpacing),
        ) {
            YappText(
                text = date.format(AppDateFormatter.dayOfWeek),
                style = if (isMarked) attendedWeekdayStyle else YappTypography.scaleT1Regular,
                color = YappHomeColor.subtle,
            )
            if (isMarked) {
                HomeMarkedDate(dayOfMonth = date.dayOfMonth, attendanceResult = attendanceResult)
                return@Column
            }
            Box(
                modifier =
                    Modifier.size(20.dp).background(
                        if (isToday) YappHomeColor.action else Color.Transparent,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                YappText(date.dayOfMonth.toString(), YappTypography.scaleT2Medium, color)
            }
        }
    }
}

@Composable
internal fun HomeMarkedDate(
    dayOfMonth: Int,
    attendanceResult: AttendanceResultStatus?,
) {
    val isPresent = attendanceResult == null || attendanceResult == AttendanceResultStatus.PRESENT
    val isAbsent = attendanceResult == AttendanceResultStatus.ABSENT
    Box(
        modifier = Modifier.size(if (isPresent) 24.dp else 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!isPresent) {
            val color = if (isAbsent) YappHomeColor.error else YappHomeColor.action
            Box(Modifier.size(20.dp).background(color, CircleShape))
        } else {
            Image(
                painter = painterResource(R.drawable.ic_home_attendance_checked_in),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        }
        YappText(dayOfMonth.toString(), YappTypography.scaleT2Medium, YappHomeColor.surface)
    }
    YappText(
        text =
            stringResource(
                when (attendanceResult) {
                    AttendanceResultStatus.LATE -> DesignSystemR.string.home_late_marker
                    AttendanceResultStatus.EARLY_LEAVE -> DesignSystemR.string.home_early_leave_marker
                    AttendanceResultStatus.LATE_AND_EARLY_LEAVE -> DesignSystemR.string.home_late_early_leave_marker
                    AttendanceResultStatus.ABSENT -> DesignSystemR.string.home_absent_marker
                    AttendanceResultStatus.EXCUSED_ABSENCE -> DesignSystemR.string.home_excused_marker
                    else -> DesignSystemR.string.home_attendance_marker
                },
            ),
        style = YappTypography.scaleT1Regular,
        color =
            when {
                isAbsent -> YappHomeColor.error
                !isPresent -> YappHomeColor.subtle
                else -> YappHomeColor.brand
            },
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    when {
                        isAbsent -> YappMainColor.criticalWeak
                        !isPresent -> YappHomeColor.background
                        else -> YappMainColor.brandWeakSurface
                    },
                ),
        textAlign = TextAlign.Center,
    )
}

private const val DAYS_IN_WEEK = 7

private fun DrawScope.drawCalendarSeparator(
    x: Float,
    color: Color,
) {
    drawLine(
        color = color,
        start = Offset(x, 0f),
        end = Offset(x, size.height),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
    )
}
