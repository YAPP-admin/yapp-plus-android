package com.yapp.plus.data.attendance

import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.attendance.model.CurrentAttendanceReport
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class CurrentAttendanceReportResponse(
    val reportId: Long?,
    val types: List<String>,
    val reason: String?,
    val submittedAt: String?,
) {
    fun toDomain(): CurrentAttendanceReport? {
        if (reportId == null) {
            check(types.isEmpty() && submittedAt == null && reason == null)
            return null
        }
        check(reportId > 0)
        val selections = types.map(AttendanceReportType::valueOf).toSet()
        check(selections.isNotEmpty() && selections.size == types.size)
        check(AttendanceReportType.ABSENT !in selections || selections.size == 1)
        return CurrentAttendanceReport(reportId, selections, reason, Instant.parse(submittedAt))
    }
}
