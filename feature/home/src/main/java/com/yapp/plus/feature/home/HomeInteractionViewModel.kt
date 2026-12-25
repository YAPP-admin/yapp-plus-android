package com.yapp.plus.feature.home

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.mapper.toUiIssue
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.core.ui.model.HomeAttendanceLocationIssue
import com.yapp.plus.domain.attendance.model.AttendanceException
import com.yapp.plus.domain.attendance.model.AttendanceLocationFailure
import com.yapp.plus.domain.attendance.model.AttendanceLocationReading
import com.yapp.plus.domain.attendance.model.AttendanceReportFailure
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import com.yapp.plus.domain.attendance.policy.AttendanceCodePolicy
import com.yapp.plus.domain.attendance.policy.AttendanceLocationPolicy
import com.yapp.plus.domain.attendance.policy.AttendanceReportPolicy
import com.yapp.plus.domain.attendance.repository.AttendanceRepository
import com.yapp.plus.domain.session.repository.SessionDistanceRepository
import com.yapp.plus.feature.home.attendance.model.HomeAttendanceAttempt
import com.yapp.plus.feature.home.model.HomeInteractionEvent
import com.yapp.plus.feature.home.model.HomeInteractionUiState
import com.yapp.plus.feature.home.model.HomeSheet
import com.yapp.plus.feature.home.model.HomeSubmissionStage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import com.yapp.plus.core.designsystem.R as DesignSystemR

@HiltViewModel
internal class HomeInteractionViewModel
    @Inject
    constructor(
        private val attendanceRepository: AttendanceRepository,
        private val distanceRepository: SessionDistanceRepository,
    ) : BaseViewModel<HomeInteractionUiState, HomeInteractionEvent>(HomeInteractionUiState()) {
        private var attendanceSessionId: Long? = null
        private var pendingPermissionAttempt: HomeAttendanceAttempt? = null
        private var locationCheck: Job? = null

        fun openReport() {
            if (uiState.value.isSubmitting) return
            updateState {
                it.copy(
                    sheet = HomeSheet.ReportType,
                    reportType = null,
                    reportId = null,
                    reportSubmittedAt = null,
                    reportTypes = emptySet(),
                    hasReportLoadError = false,
                    reportReason = "",
                    errorResource = null,
                    isInvalidCode = false,
                )
            }
            loadReport()
        }

        fun retryReport() {
            if (!uiState.value.isSubmitting && uiState.value.hasReportLoadError) loadReport()
        }

        private fun loadReport() {
            updateState { it.copy(hasReportLoadError = false) }
            updateSubmissionStage(HomeSubmissionStage.LoadingReport)
            viewModelScope.launch {
                try {
                    val report = attendanceRepository.fetchCurrentReport()
                    ensureActive()
                    updateState {
                        it.copy(
                            sheet = if (report == null) HomeSheet.ReportType else HomeSheet.ReportSummary,
                            reportId = report?.reportId,
                            reportSubmittedAt = report?.submittedAt,
                            reportTypes = report?.types.orEmpty(),
                            reportReason = report?.reason.orEmpty(),
                        )
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    updateState { it.copy(hasReportLoadError = true) }
                    showSubmissionError(exception)
                } finally {
                    updateState { it.copy(submissionStage = HomeSubmissionStage.Idle) }
                }
            }
        }

        fun editReport() {
            if (uiState.value.sheet == HomeSheet.ReportSummary && !uiState.value.isSubmitting) {
                updateState { it.copy(sheet = HomeSheet.ReportType, errorResource = null) }
            }
        }

        fun previousReportStep() {
            if (uiState.value.sheet == HomeSheet.ReportReason && !uiState.value.isSubmitting) {
                updateState { it.copy(sheet = HomeSheet.ReportType, errorResource = null) }
            }
        }

        fun selectReportType(type: AttendanceReportType) {
            if (uiState.value.sheet != HomeSheet.ReportType ||
                uiState.value.isSubmitting ||
                uiState.value.hasReportLoadError
            ) {
                return
            }
            updateState {
                val selected = it.selectedReportTypes
                val types =
                    when {
                        type in selected -> selected - type
                        type == AttendanceReportType.ABSENT -> setOf(type)
                        else -> selected - AttendanceReportType.ABSENT + type
                    }
                it.copy(reportType = null, reportTypes = types, errorResource = null)
            }
        }

        fun updateReportReason(value: String) {
            if (uiState.value.isSubmitting || uiState.value.hasReportLoadError) return
            updateState { it.copy(reportReason = value, errorResource = null) }
        }

        fun confirmReport(
            sessionDate: LocalDate?,
            startTime: LocalTime?,
            now: Instant = Instant.now(),
        ) {
            val state = uiState.value
            if (!AttendanceReportPolicy.canSubmit(sessionDate, startTime, now)) {
                updateState { it.copy(errorResource = DesignSystemR.string.home_report_closed) }
                return
            }
            val types = state.selectedReportTypes
            if (types.isEmpty() || state.hasReportLoadError) return
            if (state.isSubmitting) return
            if (state.sheet == HomeSheet.ReportType) {
                updateState { it.copy(sheet = HomeSheet.ReportReason) }
                return
            }
            if (state.sheet != HomeSheet.ReportReason) return
            if (!state.isReportReasonValid) {
                val error =
                    if (state.reportReason.isBlank() ||
                        AttendanceReportPolicy.reasonLength(state.reportReason) < 2
                    ) {
                        DesignSystemR.string.home_report_reason_required
                    } else {
                        DesignSystemR.string.home_report_invalid
                    }
                updateState { it.copy(errorResource = error) }
                return
            }
            submit(
                operation = { attendanceRepository.saveReport(state.reportId, types, state.reportReason) },
                onSuccess = {
                    updateState { it.copy(sheet = HomeSheet.None) }
                    sendEvent(HomeInteractionEvent.ReportCompleted)
                },
            )
        }

        fun openAttendanceCode(sessionId: Long) {
            if (uiState.value.isSubmitting || sessionId <= 0) return
            attendanceSessionId = sessionId
            updateState {
                it.copy(
                    sheet = HomeSheet.AttendanceCode,
                    code = "",
                    errorResource = null,
                    isInvalidCode = false,
                    locationIssue = null,
                )
            }
        }

        fun dismissSheet() {
            if (uiState.value.isSubmitting) return
            attendanceSessionId = null
            updateState {
                it.copy(sheet = HomeSheet.None, errorResource = null, locationIssue = null)
            }
        }

        fun updateCode(code: String) {
            if (uiState.value.isSubmitting) return
            val digits = code.filter { it in '0'..'9' }.take(AttendanceCodePolicy.LENGTH)
            updateState {
                it.copy(
                    code = digits,
                    errorResource = null,
                    isInvalidCode = false,
                    locationIssue = null,
                )
            }
        }

        fun confirmAttendance(
            session: CurrentWeekSessionUiModel?,
            hasPrecisePermission: Boolean,
        ): Boolean {
            val attempt = createAttendanceAttempt(session) ?: return false
            if (hasPrecisePermission) {
                checkLocation(attempt)
                return false
            }
            pendingPermissionAttempt = attempt
            updateSubmissionStage(HomeSubmissionStage.RequestingLocationPermission)
            return true
        }

        private fun createAttendanceAttempt(session: CurrentWeekSessionUiModel?): HomeAttendanceAttempt? {
            val state = uiState.value
            if (state.isSubmitting || state.sheet != HomeSheet.AttendanceCode) return null
            val code = state.code.takeIf { it.length == AttendanceCodePolicy.LENGTH }?.toIntOrNull()
            if (code == null) {
                updateState {
                    it.copy(
                        errorResource = DesignSystemR.string.home_code_required,
                        isInvalidCode = true,
                        locationIssue = null,
                    )
                }
                return null
            }
            val coordinates = session?.coordinates?.takeIf { it.isValid }
            if (session == null ||
                session.sessionId != attendanceSessionId ||
                session.attendanceStatus != AttendanceStatusUiModel.Available ||
                coordinates == null
            ) {
                showLocationIssue(HomeAttendanceLocationIssue.SessionUnavailable)
                return null
            }
            return HomeAttendanceAttempt(session.sessionId, code, coordinates)
        }

        fun onAttendancePermissionResult(
            session: CurrentWeekSessionUiModel?,
            hasPrecisePermission: Boolean,
            hasApproximatePermission: Boolean,
        ) {
            val attempt = pendingPermissionAttempt ?: return
            pendingPermissionAttempt = null
            when {
                !attempt.matches(
                    session?.sessionId,
                    session?.coordinates,
                    session?.attendanceStatus == AttendanceStatusUiModel.Available,
                ) ->
                    showLocationIssue(HomeAttendanceLocationIssue.SessionUnavailable)
                hasPrecisePermission -> checkLocation(attempt)
                hasApproximatePermission ->
                    showLocationIssue(HomeAttendanceLocationIssue.PrecisePermissionRequired)
                else -> showLocationIssue(HomeAttendanceLocationIssue.PermissionDenied)
            }
        }

        fun cancelAttendanceLocation() {
            val stage = uiState.value.submissionStage
            if (stage != HomeSubmissionStage.CheckingLocation &&
                stage != HomeSubmissionStage.RequestingLocationPermission
            ) {
                return
            }
            pendingPermissionAttempt = null
            locationCheck?.cancel()
            locationCheck = null
            updateSubmissionStage(HomeSubmissionStage.Idle)
        }

        fun onLocationSettingsUnavailable() {
            if (uiState.value.isSubmitting) return
            showLocationIssue(HomeAttendanceLocationIssue.SettingsUnavailable)
        }

        private fun checkLocation(attempt: HomeAttendanceAttempt) {
            updateSubmissionStage(HomeSubmissionStage.CheckingLocation)
            locationCheck =
                viewModelScope.launch {
                    val distance = measureAttendanceDistance(attempt)
                    ensureActive()
                    val issue = AttendanceLocationPolicy.blockingReason(distance)?.toUiIssue()
                    if (issue == null) submitVerifiedLocation(attempt) else showLocationIssue(issue)
                }
        }

        private suspend fun measureAttendanceDistance(attempt: HomeAttendanceAttempt): AttendanceLocationReading =
            try {
                distanceRepository.fetchPreciseDistanceTo(attempt.coordinates)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                AttendanceLocationReading.Failed(AttendanceLocationFailure.UNAVAILABLE)
            }

        private fun submitVerifiedLocation(attempt: HomeAttendanceAttempt) {
            val sessionId = attempt.sessionId
            submit(
                operation = { attendanceRepository.verifyAttendance(sessionId, attempt.code) },
                onSuccess = {
                    updateState {
                        it.copy(
                            sheet = HomeSheet.None,
                            verifiedSessionId = sessionId,
                        )
                    }
                },
            )
        }

        private fun updateSubmissionStage(stage: HomeSubmissionStage) {
            updateState {
                it.copy(
                    submissionStage = stage,
                    errorResource = null,
                    isInvalidCode = false,
                    locationIssue = null,
                )
            }
        }

        private fun showLocationIssue(issue: HomeAttendanceLocationIssue) {
            updateState {
                it.copy(
                    submissionStage = HomeSubmissionStage.Idle,
                    errorResource = null,
                    isInvalidCode = false,
                    locationIssue = issue,
                )
            }
        }

        private fun <T> submit(
            operation: suspend () -> T,
            onSuccess: suspend (T) -> Unit,
        ) {
            updateSubmissionStage(HomeSubmissionStage.Submitting)
            viewModelScope.launch {
                try {
                    val result = operation()
                    ensureActive()
                    onSuccess(result)
                } catch (cancellationException: CancellationException) {
                    throw cancellationException
                } catch (exception: Exception) {
                    showSubmissionError(exception)
                } finally {
                    updateState { it.copy(submissionStage = HomeSubmissionStage.Idle) }
                }
            }
        }

        private fun showSubmissionError(exception: Exception) {
            val attendanceException = exception as? AttendanceException
            val isInvalidCode = attendanceException?.isInvalidCode == true
            val errorResource =
                if (isInvalidCode) {
                    DesignSystemR.string.home_code_invalid
                } else {
                    reportErrorResource(attendanceException?.reportFailure)
                }
            updateState {
                it.copy(isInvalidCode = isInvalidCode, errorResource = errorResource)
            }
        }

        fun acknowledgeAttendanceComplete() {
            updateState { it.copy(verifiedSessionId = null) }
        }

        private companion object {
        }
    }

private fun reportErrorResource(failure: AttendanceReportFailure?): Int =
    when (failure) {
        AttendanceReportFailure.NOT_ELIGIBLE -> DesignSystemR.string.home_report_not_eligible
        AttendanceReportFailure.SESSION_NOT_FOUND -> DesignSystemR.string.home_report_no_session
        AttendanceReportFailure.UNAVAILABLE -> DesignSystemR.string.home_report_unavailable
        AttendanceReportFailure.SESSION_CHANGED -> DesignSystemR.string.home_report_session_changed
        AttendanceReportFailure.INVALID_REPORT -> DesignSystemR.string.home_report_invalid
        AttendanceReportFailure.ALREADY_EXISTS -> DesignSystemR.string.home_report_already_exists
        AttendanceReportFailure.NOT_FOUND -> DesignSystemR.string.home_report_not_found
        AttendanceReportFailure.UNKNOWN, null -> DesignSystemR.string.home_submit_error
    }
