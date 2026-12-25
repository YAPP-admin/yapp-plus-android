package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus

data class HomeAttendanceResult(
    val sessionId: Long,
    val status: AttendanceResultStatus,
)

internal fun CurrentWeekSessionUiModel.homeAttendanceDisplayStatus(
    historyStatus: AttendanceResultStatus? = null,
): AttendanceResultStatus? =
    attendanceDisplayStatus ?: historyStatus ?: when (attendanceStatus) {
        AttendanceStatusUiModel.CheckedIn -> AttendanceResultStatus.PRESENT
        AttendanceStatusUiModel.Absent -> AttendanceResultStatus.ABSENT
        else -> null
    }

internal fun AttendanceResultStatus?.hasHomeMark(): Boolean = this != null && this != AttendanceResultStatus.UNDECIDED
