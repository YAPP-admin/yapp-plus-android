package com.yapp.plus.feature.home.components

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.core.ui.model.homeSessionStartFormat
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.home.model.HomeAttendanceResult
import com.yapp.plus.feature.home.model.hasHomeMark
import com.yapp.plus.feature.home.model.homeAttendanceDisplayStatus
import com.yapp.plus.feature.home.model.mapUrl
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun HomeSessionCard(
    state: AttendanceUiState<CurrentWeekSessionUiModel>,
    modifier: Modifier = Modifier,
    onAttendanceClick: () -> Unit = {},
    now: LocalDateTime = LocalDateTime.now(SEOUL_ZONE),
    attendanceResult: HomeAttendanceResult? = null,
    isActiveStaff: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = YappHomeColor.surface,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state) {
                AttendanceUiState.Loading ->
                    Box(
                        Modifier.fillMaxWidth().height(179.dp),
                        Alignment.Center,
                    ) { CircularProgressIndicator(color = YappHomeColor.brand) }
                AttendanceUiState.Inactive ->
                    YappText(
                        stringResource(DesignSystemR.string.session_inactive),
                        YappTypography.scaleT7Bold,
                        YappHomeColor.text,
                        Modifier.padding(vertical = 24.dp),
                    )
                AttendanceUiState.Empty ->
                    YappText(
                        stringResource(DesignSystemR.string.attendance_home_session_empty),
                        YappTypography.scaleT7Bold,
                        YappHomeColor.text,
                        Modifier.padding(vertical = 24.dp),
                    )
                AttendanceUiState.Error -> HomeSessionError()
                is AttendanceUiState.Content ->
                    HomeSessionContent(
                        session = state.value,
                        now = now,
                        onAttendanceClick = onAttendanceClick,
                        attendanceResult = attendanceResult?.takeIf { it.sessionId == state.value.sessionId }?.status,
                        isActiveStaff = isActiveStaff,
                    )
            }
        }
    }
}

@Composable
internal fun HomeSessionError(
    @StringRes messageResource: Int = DesignSystemR.string.attendance_home_session_error,
) {
    YappText(
        stringResource(messageResource),
        YappTypography.scaleT4Medium,
        YappHomeColor.muted,
    )
}

@Composable
internal fun HomeSessionContent(
    session: CurrentWeekSessionUiModel,
    now: LocalDateTime,
    onAttendanceClick: () -> Unit,
    attendanceResult: AttendanceResultStatus? = null,
    isActiveStaff: Boolean = false,
) {
    val attendanceStatus = session.attendanceStatus
    val displayStatus = session.homeAttendanceDisplayStatus(attendanceResult)
    val isMarked = displayStatus.hasHomeMark()
    val isAvailable = attendanceStatus == AttendanceStatusUiModel.Available
    val isLegacyAbsence =
        session.attendanceDisplayStatus == null &&
            attendanceResult == AttendanceResultStatus.ABSENT
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val mapUrl = session.mapUrl()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HomeSessionVenue(
            location =
                if (session.type == SessionType.TEAM) {
                    stringResource(DesignSystemR.string.home_team_result_session_location, session.teamTimeLabel())
                } else {
                    session.location
                },
            onClick =
                mapUrl?.let { url ->
                    {
                        runCatching { uriHandler.openUri(url) }.onFailure {
                            Toast
                                .makeText(
                                    context,
                                    DesignSystemR.string.home_map_unavailable,
                                    Toast.LENGTH_SHORT,
                                ).show()
                        }
                    }
                },
        )
        val titleResource =
            if (session.sessionDate == now.toLocalDate()) {
                DesignSystemR.string.home_today_title
            } else {
                DesignSystemR.string.home_week_title
            }
        val sessionSuffix = stringResource(DesignSystemR.string.home_session_name_suffix)
        YappText(
            stringResource(titleResource, session.name.removeSuffix(sessionSuffix).trim()),
            YappTypography.scaleT7Bold,
            YappHomeColor.text,
        )
    }
    session.weekStartDate?.let { weekStartDate ->
        HomeWeekCalendar(
            weekStartDate = weekStartDate,
            sessionDate = session.sessionDate,
            today = now.toLocalDate(),
            attendanceResult = displayStatus,
        )
    }
    if (isActiveStaff) {
        YappText(
            stringResource(DesignSystemR.string.home_staff_not_attendance_target),
            YappTypography.scaleT4Medium,
            YappHomeColor.muted,
        )
        return
    }
    val minimumActionSize =
        if (isMarked) 0.dp else LocalMinimumInteractiveComponentSize.current
    val actionSize =
        if (isMarked) YappButtonSize.HomeSecondarySmall else YappButtonSize.HomeSecondary
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumActionSize) {
        YappButton(
            text =
                if (!isAvailable || isLegacyAbsence) {
                    displayStatus?.let { attendanceDisplayMessage(it) } ?: attendanceButtonText(session, now)
                } else {
                    attendanceButtonText(session, now)
                },
            onClick = onAttendanceClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = isAvailable && !isLegacyAbsence,
            variant = YappButtonVariant.HomeAttendance,
            size = actionSize,
        )
    }
}

@Composable
internal fun HomeSessionVenue(
    location: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
            onClick?.let {
                Modifier.noRippleClickable(
                    onClickLabel = stringResource(DesignSystemR.string.home_open_map),
                    role = Role.Button,
                    onClick = it,
                )
            } ?: Modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(DesignSystemR.drawable.ic_map_pin),
            null,
            Modifier
                .size(14.dp),
            YappHomeColor.placeholder,
        )
        YappText(
            location,
            YappTypography.scaleT3Medium,
            YappHomeColor.subtle,
        )
    }
}

@Composable
private fun attendanceDisplayMessage(status: AttendanceResultStatus): String? =
    when (status) {
        AttendanceResultStatus.UNDECIDED -> null
        AttendanceResultStatus.PRESENT -> stringResource(AttendanceStatusUiModel.CheckedIn.messageResource)
        AttendanceResultStatus.LATE -> stringResource(DesignSystemR.string.home_late_attended)
        AttendanceResultStatus.EARLY_LEAVE -> stringResource(DesignSystemR.string.home_early_leave_attended)
        AttendanceResultStatus.LATE_AND_EARLY_LEAVE ->
            stringResource(
                DesignSystemR.string.home_late_early_leave_attended,
            )
        AttendanceResultStatus.ABSENT -> stringResource(DesignSystemR.string.home_absent_attended)
        AttendanceResultStatus.EXCUSED_ABSENCE -> stringResource(DesignSystemR.string.home_excused_attended)
    }

@Composable
private fun attendanceButtonText(
    session: CurrentWeekSessionUiModel,
    now: LocalDateTime,
): String =
    when (val status = session.attendanceStatus) {
        AttendanceStatusUiModel.Available -> stringResource(DesignSystemR.string.attendance_home_session_action)
        AttendanceStatusUiModel.NotOpen -> attendanceNotOpenText(session, now)
        AttendanceStatusUiModel.CheckedIn,
        AttendanceStatusUiModel.NotEligible,
        AttendanceStatusUiModel.PendingApproval,
        AttendanceStatusUiModel.Absent,
        AttendanceStatusUiModel.Rejected,
        -> stringResource(status.messageResource)
    }

@Composable
private fun attendanceNotOpenText(
    session: CurrentWeekSessionUiModel,
    now: LocalDateTime,
): String {
    val sessionDate = session.sessionDate
    val startTime = session.startTime
    return when {
        sessionDate?.isAfter(now.toLocalDate()) == true ->
            stringResource(
                DesignSystemR.string.home_session_starts,
                startTime?.let { sessionDate.atTime(it).format(homeSessionStartFormat) }
                    ?: stringResource(
                        DesignSystemR.string.home_session_day_with_time,
                        sessionDate.dayOfMonth,
                        session.startTimeLabel,
                    ),
            )
        sessionDate == now.toLocalDate() && startTime?.isAfter(now.toLocalTime()) == true ->
            stringResource(
                DesignSystemR.string.home_attendance_opens,
                startTime.format(AppDateFormatter.timeHourMinute),
            )
        else -> stringResource(DesignSystemR.string.attendance_status_not_open)
    }
}

@Preview(name = "Home session card", widthDp = 361)
@Composable
private fun HomeSessionCardPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSessionCard(
            state =
                AttendanceUiState.Content(
                    CurrentWeekSessionUiModel(
                        name = "OT 세션",
                        startTimeLabel = "오후 2시",
                        location = "DMC 첨단산업센터",
                        attendanceStatus = AttendanceStatusUiModel.Available,
                        sessionId = 1,
                        weekStartDate = LocalDate.of(2026, 10, 18),
                        sessionDate = LocalDate.of(2026, 10, 24),
                        startTime = LocalTime.of(14, 0),
                    ),
                ),
        )
    }
}
