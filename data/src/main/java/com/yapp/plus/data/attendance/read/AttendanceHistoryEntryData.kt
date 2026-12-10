package com.yapp.plus.data.attendance.read

import com.yapp.plus.domain.attendance.model.AttendanceDetail
import com.yapp.plus.domain.attendance.model.AttendanceHistoryEntry
import com.yapp.plus.domain.attendance.model.AttendanceStaffDecision

data class AttendanceHistoryEntryData(
    val sessionId: Long,
    val sessionName: String,
    val attendanceStatus: String?,
    val staffDecisionStatus: String?,
    val attendanceDetails: List<String>? = null,
) {
    internal fun toDomain(): AttendanceHistoryEntry {
        require(sessionId > 0 && sessionName.isNotBlank())
        return AttendanceHistoryEntry(
            sessionId = sessionId,
            sessionName = sessionName,
            details = toDomainDetails(),
            staffDecision = staffDecisionStatus?.let(AttendanceStaffDecision::valueOf),
        )
    }

    private fun toDomainDetails(): List<AttendanceDetail> {
        val details = attendanceDetails
        if (details != null) {
            require(details.isNotEmpty())
            return details.map(AttendanceDetail::valueOf)
        }

        return when (val legacyStatus = requireNotNull(attendanceStatus)) {
            "LATE_AND_EARLY_LEAVE" ->
                listOf(AttendanceDetail.LATE, AttendanceDetail.EARLY_LEAVE)
            else -> listOf(AttendanceDetail.valueOf(legacyStatus))
        }
    }
}
