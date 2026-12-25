package com.yapp.plus.feature.my.model

import com.yapp.plus.domain.attendance.model.AttendanceDetail
import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.AttendanceStaffDecision

internal object MyAttendanceHistoryMapper {
    fun toUiState(page: AttendanceHistoryPage): MyAttendanceHistoryState.Content =
        MyAttendanceHistoryState.Content(
            summary =
                MySessionSummary(
                    totalSessionCount = page.totalSessionCount,
                    remainingSessionCount = (page.totalSessionCount - page.startedSessionCount).coerceAtLeast(0),
                    progressPercent =
                        if (page.totalSessionCount > 0) {
                            (page.startedSessionCount.toLong() * 100 / page.totalSessionCount).toInt().coerceIn(0, 100)
                        } else {
                            null
                        },
                ),
            items =
                page.items.map {
                    MyAttendanceHistoryItem(
                        sessionId = it.sessionId,
                        sessionName = it.sessionName,
                        statuses = it.details.map { detail -> detail.toUiStatus(it.staffDecision) },
                    )
                },
            nextCursor = page.nextCursor,
        )

    private fun AttendanceDetail.toUiStatus(staffDecision: AttendanceStaffDecision?) =
        when (this) {
            AttendanceDetail.PRESENT -> MyAttendanceStatus.Present
            AttendanceDetail.LATE -> MyAttendanceStatus.Late
            AttendanceDetail.ABSENT -> MyAttendanceStatus.Absent
            AttendanceDetail.UNEXCUSED_ABSENT -> MyAttendanceStatus.UnexcusedAbsence
            AttendanceDetail.EARLY_LEAVE -> MyAttendanceStatus.EarlyLeave
            AttendanceDetail.LATE_ONE_HOUR -> MyAttendanceStatus.LateOneHour
            AttendanceDetail.LATE_THREE_HOUR -> MyAttendanceStatus.LateThreeHours
            AttendanceDetail.UNEXCUSED_LATE_ONE_HOUR ->
                MyAttendanceStatus.UnexcusedLateOneHour
            AttendanceDetail.UNEXCUSED_LATE_THREE_HOUR ->
                MyAttendanceStatus.UnexcusedLateThreeHours
            AttendanceDetail.EARLY_LEAVE_ONE_HOUR -> MyAttendanceStatus.EarlyLeaveOneHour
            AttendanceDetail.EARLY_LEAVE_THREE_HOUR -> MyAttendanceStatus.EarlyLeaveThreeHours
            AttendanceDetail.UNEXCUSED_EARLY_LEAVE_ONE_HOUR ->
                MyAttendanceStatus.UnexcusedEarlyLeaveOneHour
            AttendanceDetail.UNEXCUSED_EARLY_LEAVE_THREE_HOUR ->
                MyAttendanceStatus.UnexcusedEarlyLeaveThreeHours
            AttendanceDetail.EXCUSED_ABSENCE -> MyAttendanceStatus.ExcusedAbsence
            AttendanceDetail.UNDECIDED -> staffDecision.toPendingUiStatus()
        }

    private fun AttendanceStaffDecision?.toPendingUiStatus(): MyAttendanceStatus =
        when (this) {
            AttendanceStaffDecision.PENDING -> MyAttendanceStatus.Pending
            AttendanceStaffDecision.REJECTED -> MyAttendanceStatus.Rejected
            AttendanceStaffDecision.NOT_SUBMITTED -> MyAttendanceStatus.NotSubmitted
            AttendanceStaffDecision.NOT_SELECTED -> MyAttendanceStatus.NotSelected
            else -> MyAttendanceStatus.Undecided
        }
}

internal fun AttendanceHistoryPage.toUiState(): MyAttendanceHistoryState.Content =
    MyAttendanceHistoryMapper.toUiState(this)
