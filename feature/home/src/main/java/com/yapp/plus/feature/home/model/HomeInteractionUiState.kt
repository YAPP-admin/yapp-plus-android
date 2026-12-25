package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.HomeAttendanceLocationIssue
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.attendance.policy.AttendanceReportPolicy
import java.time.Instant

data class HomeInteractionUiState(
    val sheet: HomeSheet = HomeSheet.None,
    val code: String = "",
    val submissionStage: HomeSubmissionStage = HomeSubmissionStage.Idle,
    val locationIssue: HomeAttendanceLocationIssue? = null,
    val errorResource: Int? = null,
    val isInvalidCode: Boolean = false,
    val verifiedSessionId: Long? = null,
    val reportType: AttendanceReportType? = null,
    val reportReason: String = "",
    val reportId: Long? = null,
    val reportTypes: Set<AttendanceReportType> = emptySet(),
    val hasReportLoadError: Boolean = false,
    val reportSubmittedAt: Instant? = null,
) {
    val selectedReportTypes: Set<AttendanceReportType>
        get() = reportTypes.ifEmpty { setOfNotNull(reportType) }

    val isSubmitting: Boolean
        get() = submissionStage != HomeSubmissionStage.Idle

    val isReportReasonValid: Boolean
        get() = AttendanceReportPolicy.isReasonValid(reportReason)
}
