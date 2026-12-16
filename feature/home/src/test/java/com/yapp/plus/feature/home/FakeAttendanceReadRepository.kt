package com.yapp.plus.feature.home

import com.yapp.plus.domain.attendance.model.AttendanceHistoryPage
import com.yapp.plus.domain.attendance.model.AttendanceScore
import com.yapp.plus.domain.attendance.repository.AttendanceReadRepository

internal class FakeAttendanceReadRepository : AttendanceReadRepository {
    var pages =
        mapOf<String?, AttendanceHistoryPage>(
            null to AttendanceHistoryPage(0, 0, emptyList(), null),
        )
    var failure: Exception? = null
    val requestedCursors = mutableListOf<String?>()

    override suspend fun fetchScore(): AttendanceScore? = null

    override suspend fun fetchHistory(cursor: String?): AttendanceHistoryPage {
        requestedCursors += cursor
        failure?.let { throw it }
        return checkNotNull(pages[cursor])
    }
}
