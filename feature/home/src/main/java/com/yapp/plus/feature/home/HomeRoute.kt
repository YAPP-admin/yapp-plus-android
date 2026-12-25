package com.yapp.plus.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.repeatOnLifecycle
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheet
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheetVariant
import com.yapp.plus.core.designsystem.components.toast.YappToastData
import com.yapp.plus.core.designsystem.components.toast.YappToastHost
import com.yapp.plus.core.designsystem.components.toast.YappToastManager
import com.yapp.plus.core.designsystem.components.toast.YappToastType
import com.yapp.plus.core.ui.ObserveAsEvents
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.AttendanceResultStatus
import com.yapp.plus.domain.attendance.policy.AttendanceReportPolicy
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.home.approval.HomeTeamApprovalRoute
import com.yapp.plus.feature.home.attendance.HomeAttendanceCodeRoute
import com.yapp.plus.feature.home.components.HomeReportSheet
import com.yapp.plus.feature.home.components.HomeSheetContent
import com.yapp.plus.feature.home.components.HomeWeekCalendar
import com.yapp.plus.feature.home.model.HomeInteractionEvent
import com.yapp.plus.feature.home.model.HomeSheet
import com.yapp.plus.feature.home.model.HomeSubmissionStage
import com.yapp.plus.feature.home.model.isTeamVerificationWeek
import com.yapp.plus.feature.home.model.shouldShowReportTip
import com.yapp.plus.feature.home.team.verification.HomeTeamAttendanceRoute
import kotlinx.coroutines.delay
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DesignSystemR

private const val HOME_CLOCK_REFRESH_MILLIS = 1_000L
private val teamCalendarDayHeight = 58.dp

@Composable
fun HomeRoute(
    toastManager: YappToastManager,
    modifier: Modifier = Modifier,
    onNotificationsClick: (() -> Unit)? = null,
    onSessionsClick: () -> Unit = {},
    onNoticeClick: (Long) -> Unit = {},
    onAttendanceComplete: () -> Unit = {},
    onContactStaff: () -> Unit = {},
    afterpartyBanner: (@Composable () -> Unit)? = null,
    teamVerificationBanner: (@Composable () -> Unit)? = null,
) {
    val viewModel: HomeViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val interactionViewModel: HomeInteractionViewModel = hiltViewModel()
    val interaction by interactionViewModel.uiState.collectAsStateWithLifecycle()

    val reportCompleteText = stringResource(DesignSystemR.string.home_report_complete)
    val session = (state.currentWeekSchedule as? AttendanceUiState.Content)?.value

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onHomeEntered() }
    val now by produceState(Instant.now(), session?.sessionId) {
        while (true) {
            value = Instant.now()
            delay(HOME_CLOCK_REFRESH_MILLIS)
        }
    }

    val verifiedSessionId = interaction.verifiedSessionId
    LaunchedEffect(verifiedSessionId, lifecycleOwner) {
        if (verifiedSessionId == null) return@LaunchedEffect
        viewModel.markAttendanceVerified(verifiedSessionId)
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            onAttendanceComplete()
            interactionViewModel.acknowledgeAttendanceComplete()
        }
    }

    LaunchedEffect(interaction.errorResource) {
        if (interaction.errorResource == DesignSystemR.string.home_report_session_changed) {
            viewModel.retryCurrentWeekSchedule()
        }
    }
    HomeTeamApprovalRoute(
        sessionId = session?.takeIf { it.type == SessionType.TEAM && !state.isActiveStaff }?.sessionId,
    ) { shownResults, onResultShown ->
        HomeTeamAttendanceRoute(
            schedule = if (state.isActiveStaff) AttendanceUiState.Inactive else state.currentWeekSchedule,
            now = now,
            scheduleRevision = state.teamScheduleRevision,
            canShowResult =
                interaction.sheet == HomeSheet.None &&
                    lifecycleState.isAtLeast(Lifecycle.State.RESUMED) &&
                    state.isTeamScheduleFresh &&
                    !state.isRefreshing,
            shownResults = shownResults,
            onResultShown = onResultShown,
            onContactStaff = onContactStaff,
            onRefreshSchedule = viewModel::retryCurrentWeekSchedule,
            weekCalendar = { target ->
                HomeWeekCalendar(
                    weekStartDate = checkNotNull(target.weekStartDate),
                    sessionDate = target.sessionDate,
                    today = now.atZone(SEOUL_ZONE).toLocalDate(),
                    isSessionAttended =
                        target.attendanceStatus == AttendanceStatusUiModel.CheckedIn,
                    attendanceResult =
                        AttendanceResultStatus.ABSENT.takeIf {
                            target.attendanceStatus == AttendanceStatusUiModel.Absent
                        },
                    dayHeight = teamCalendarDayHeight,
                )
            },
        ) { teamSessionCard, showTeamPhotoUploadTip ->
            Box(modifier.fillMaxSize()) {
                HomeScreen(
                    state = state.currentWeekSchedule,
                    isLoading = state.isLoading,
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refreshHome,
                    modifier = Modifier.fillMaxSize(),
                    noticeState = state.weeklyNotices,
                    attendanceResult = state.attendanceResult,
                    afterpartyBanner = afterpartyBanner,
                    teamVerificationBanner = teamVerificationBanner.takeIf { isTeamVerificationWeek(session, now) },
                    showReportTip =
                        !state.isActiveStaff && shouldShowReportTip(session?.sessionDate, session?.startTime, now),
                    showTeamPhotoUploadTip = showTeamPhotoUploadTip && !state.isActiveStaff,
                    isActiveStaff = state.isActiveStaff,
                    onNotificationsClick = onNotificationsClick,
                    onAttendanceClick = {
                        session?.takeUnless { it.type == SessionType.TEAM || state.isActiveStaff }?.let {
                            interactionViewModel.openAttendanceCode(it.sessionId)
                        }
                    },
                    onSessionsClick = onSessionsClick,
                    onReportClick = { if (!state.isActiveStaff) interactionViewModel.openReport() },
                    onNoticeClick = onNoticeClick,
                    teamSessionCard = teamSessionCard,
                )
                YappToastHost(toastManager = toastManager)
            }
        }
    }
    if (interaction.sheet != HomeSheet.None) {
        YappBottomSheet(
            onDismissRequest = interactionViewModel::dismissSheet,
            onConfirm = {},
            onDismiss = {},
            title = null,
            body = null,
            confirmText = null,
            dismissText = null,
            showHandle = true,
            showActions = false,
            variant = YappBottomSheetVariant.Home,
            isDismissible = !interaction.isSubmitting,
        ) {
            if (interaction.sheet != HomeSheet.AttendanceCode) {
                val canReport =
                    AttendanceReportPolicy.canSubmit(session?.sessionDate, session?.startTime, now)
                HomeReportSheet(
                    interaction,
                    interactionViewModel::selectReportType,
                    interactionViewModel::updateReportReason,
                    {
                        interactionViewModel.confirmReport(session?.sessionDate, session?.startTime)
                    },
                    canSubmit = canReport,
                    selectedTypes = interaction.selectedReportTypes,
                    hasReportLoadError = interaction.hasReportLoadError,
                    unavailableMessage =
                        when {
                            session == null -> DesignSystemR.string.home_report_no_session
                            !canReport -> DesignSystemR.string.home_report_closed
                            else -> null
                        },
                    onEdit = interactionViewModel::editReport,
                    onPrevious = interactionViewModel::previousReportStep,
                    onRetry = interactionViewModel::retryReport,
                    onDismiss = interactionViewModel::dismissSheet,
                )
            } else {
                HomeAttendanceCodeRoute(
                    sessionId = session?.sessionId,
                    coordinates = session?.coordinates,
                    isAvailable = session?.attendanceStatus == AttendanceStatusUiModel.Available,
                    isCheckingLocation =
                        interaction.submissionStage == HomeSubmissionStage.RequestingLocationPermission ||
                            interaction.submissionStage == HomeSubmissionStage.CheckingLocation,
                    locationIssue = interaction.locationIssue,
                    sheetContent = { isCheckingLocation, locationIssue, onConfirm, onLocationRecovery ->
                        HomeSheetContent(
                            state = interaction,
                            onCodeChange = interactionViewModel::updateCode,
                            onConfirm = onConfirm,
                            isCheckingLocation = isCheckingLocation,
                            locationIssue = locationIssue,
                            onLocationRecovery = onLocationRecovery,
                        )
                    },
                    onCancelLocation = interactionViewModel::cancelAttendanceLocation,
                    onConfirmAttendance = { hasPrecisePermission ->
                        interactionViewModel.confirmAttendance(session, hasPrecisePermission)
                    },
                    onPermissionResult = { hasPrecisePermission, hasApproximatePermission ->
                        interactionViewModel.onAttendancePermissionResult(
                            session = session,
                            hasPrecisePermission = hasPrecisePermission,
                            hasApproximatePermission = hasApproximatePermission,
                        )
                    },
                    onLocationSettingsUnavailable = interactionViewModel::onLocationSettingsUnavailable,
                    onRefreshSession = viewModel::retryCurrentWeekSchedule,
                )
            }
        }
    }
    ObserveAsEvents(interactionViewModel.events) { event ->
        when (event) {
            HomeInteractionEvent.ReportCompleted ->
                toastManager.tryShow(
                    YappToastData(
                        text = reportCompleteText,
                        type = YappToastType.Default,
                    ),
                )
        }
    }
}
