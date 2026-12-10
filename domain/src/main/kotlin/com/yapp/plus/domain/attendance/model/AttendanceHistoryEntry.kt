package com.yapp.plus.domain.attendance.model

data class AttendanceHistoryEntry(
    val sessionId: Long,
    val sessionName: String,
    val status: AttendanceResultStatus,
    val staffDecision: AttendanceStaffDecision?,
    val details: List<AttendanceDetail> = legacyDetails(status),
) {
    constructor(
        sessionId: Long,
        sessionName: String,
        details: List<AttendanceDetail>,
        staffDecision: AttendanceStaffDecision?,
    ) : this(sessionId, sessionName, summaryStatus(details), staffDecision, details)

    val isAbsent: Boolean
        get() =
            AttendanceDetail.ABSENT in details ||
                AttendanceDetail.UNEXCUSED_ABSENT in details
}

private fun legacyDetails(status: AttendanceResultStatus): List<AttendanceDetail> =
    when (status) {
        AttendanceResultStatus.LATE_AND_EARLY_LEAVE ->
            listOf(AttendanceDetail.LATE, AttendanceDetail.EARLY_LEAVE)
        else -> listOf(AttendanceDetail.valueOf(status.name))
    }

private fun summaryStatus(details: List<AttendanceDetail>): AttendanceResultStatus {
    require(details.isNotEmpty())
    val hasLate = details.any { "LATE" in it.name }
    val hasEarlyLeave = details.any { "EARLY_LEAVE" in it.name }
    return when {
        hasLate && hasEarlyLeave -> AttendanceResultStatus.LATE_AND_EARLY_LEAVE
        hasLate -> AttendanceResultStatus.LATE
        hasEarlyLeave -> AttendanceResultStatus.EARLY_LEAVE
        AttendanceDetail.UNEXCUSED_ABSENT in details -> AttendanceResultStatus.ABSENT
        else -> AttendanceResultStatus.valueOf(details.first().name)
    }
}
