package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.SubmittedAttendanceReport

interface AttendanceReportQueryRepository {
    suspend fun getCurrentWeekReport(): SubmittedAttendanceReport?
}
