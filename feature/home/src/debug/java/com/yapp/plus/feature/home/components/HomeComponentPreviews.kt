package com.yapp.plus.feature.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.feature.home.HomePreviewData
import com.yapp.plus.feature.home.R
import com.yapp.plus.feature.home.model.HomeInteractionUiState
import com.yapp.plus.feature.home.model.HomeNoticeUiState
import com.yapp.plus.feature.home.model.HomeSheet
import java.time.LocalDate
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Preview(widthDp = 321)
@Composable
fun HomeCalendarPreview() {
    YappTheme {
        HomeWeekCalendar(
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 7),
            LocalDate.of(2026, 11, 3),
        )
    }
}

@Preview(widthDp = 44)
@Composable
fun HomeCalendarDayPreview() {
    YappTheme { HomeCalendarDay(LocalDate.of(2026, 11, 3), null, LocalDate.of(2026, 11, 3)) }
}

@Preview(widthDp = 43)
@Composable
private fun HomeAttendedCalendarDayPreview() {
    val date = LocalDate.of(2026, 11, 7)
    YappTheme {
        HomeCalendarDay(
            date = date,
            sessionDate = date,
            today = date,
            isMarked = true,
        )
    }
}

@Preview(widthDp = 43)
@Composable
private fun HomeAttendedDatePreview() {
    YappTheme {
        Column { HomeMarkedDate(dayOfMonth = 7, attendanceResult = AttendanceResultStatus.LATE) }
    }
}

@Preview(widthDp = 43)
@Composable
private fun HomeLateCalendarDayPreview() {
    val date = LocalDate.of(2026, 11, 7)
    YappTheme {
        HomeCalendarDay(
            date = date,
            sessionDate = date,
            today = date,
            isMarked = true,
            attendanceResult = AttendanceResultStatus.LATE,
        )
    }
}

@Preview(widthDp = 43)
@Composable
private fun HomeAbsentCalendarDayPreview() {
    val date = LocalDate.of(2026, 11, 7)
    YappTheme {
        HomeCalendarDay(
            date = date,
            sessionDate = date,
            today = date,
            isMarked = true,
            attendanceResult = AttendanceResultStatus.ABSENT,
        )
    }
}

@Preview(widthDp = 43)
@Composable
private fun HomeAdditionalAttendanceMarksPreview() {
    YappTheme {
        Column {
            for (status in listOf(
                AttendanceResultStatus.EARLY_LEAVE,
                AttendanceResultStatus.LATE_AND_EARLY_LEAVE,
                AttendanceResultStatus.EXCUSED_ABSENCE,
            )) {
                HomeMarkedDate(dayOfMonth = 7, attendanceResult = status)
            }
        }
    }
}

@Preview(widthDp = 361)
@Composable
fun HomeQuickActionsPreview() {
    YappTheme { HomeQuickActions({}) }
}

@Preview(widthDp = 176)
@Composable
fun HomeQuickActionPreview() {
    YappTheme {
        HomeQuickAction(
            stringResource(DesignSystemR.string.home_all_sessions),
            stringResource(DesignSystemR.string.home_check),
            R.drawable.home_action_sessions,
            {},
        )
    }
}

@Preview(widthDp = 361)
@Composable
fun HomeNoticeListPreview() {
    YappTheme { HomeNoticeList(HomePreviewData.notices(), {}) }
}

@Preview(widthDp = 361, heightDp = 160)
@Composable
fun HomeNoticeContentPreview() {
    YappTheme { HomeNoticeContent(HomeNoticeUiState.Error, {}) }
}

@Preview(widthDp = 361)
@Composable
fun HomeNoticeCardPreview() {
    YappTheme { HomeNoticeCard(HomePreviewData.notices().first(), {}) }
}

@Preview(widthDp = 373)
@Composable
fun HomeSheetPreview(
    @PreviewParameter(HomeSheetPreviewParameterProvider::class) sheet: HomeSheet,
) {
    val state = HomeInteractionUiState(sheet = sheet)
    YappTheme { HomeSheetContent(state, {}, {}, Modifier.padding(18.dp)) }
}

@Preview(widthDp = 337)
@Composable
fun HomeSheetHeadingPreview() {
    YappTheme { HomeSheetHeading() }
}

@Preview
@Composable
fun HomeSubmissionErrorPreview() {
    YappTheme { HomeSubmissionError(stringResource(DesignSystemR.string.home_code_invalid)) }
}

@Preview(widthDp = 361)
@Composable
fun HomeSessionContentPreview() {
    YappTheme {
        HomeSessionContent(
            session = HomePreviewData.session(),
            now = HomePreviewData.now,
            onAttendanceClick = {},
        )
    }
}

@Preview(widthDp = 361)
@Composable
fun HomeSessionErrorPreview() {
    YappTheme { HomeSessionError() }
}
