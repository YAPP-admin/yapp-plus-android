package com.yapp.plus.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.main.YappMainHeader
import com.yapp.plus.core.designsystem.components.refresh.YappPullToRefreshBox
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.time.SEOUL_ZONE
import com.yapp.plus.feature.home.components.HomeNoticeContent
import com.yapp.plus.feature.home.components.HomeQuickActions
import com.yapp.plus.feature.home.components.HomeSessionCard
import com.yapp.plus.feature.home.model.HomeAttendanceResult
import com.yapp.plus.feature.home.model.HomeNoticeUiState
import java.time.LocalDateTime
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun HomeScreen(
    state: AttendanceUiState<CurrentWeekSessionUiModel>,
    modifier: Modifier = Modifier,
    onNotificationsClick: (() -> Unit)? = null,
    onAttendanceClick: () -> Unit = {},
    onSessionsClick: () -> Unit = {},
    onReportClick: () -> Unit = {},
    onNoticeClick: (Long) -> Unit = {},
    noticeState: HomeNoticeUiState = HomeNoticeUiState.Empty,
    now: LocalDateTime = LocalDateTime.now(SEOUL_ZONE),
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    teamSessionCard: (@Composable () -> Unit)? = null,
    afterpartyBanner: (@Composable () -> Unit)? = null,
    teamVerificationBanner: (@Composable () -> Unit)? = null,
    showReportTip: Boolean = false,
    showTeamPhotoUploadTip: Boolean = false,
    attendanceResult: HomeAttendanceResult? = null,
    isActiveStaff: Boolean = false,
) {
    if (isLoading) {
        Box(
            modifier.fillMaxSize().background(YappHomeColor.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = YappHomeColor.brand)
        }
        return
    }
    Column(modifier.fillMaxSize().background(YappHomeColor.background)) {
        YappMainHeader(
            title = stringResource(DesignSystemR.string.attendance_home_title),
            iconResource = onNotificationsClick?.let { DesignSystemR.drawable.ic_notification },
            iconDescription = stringResource(DesignSystemR.string.attendance_home_notifications),
            onIconClick = onNotificationsClick ?: {},
            horizontalPadding = 16.dp,
            iconTint = YappHomeColor.subtle,
            leadingContent = {
                Image(
                    painterResource(DesignSystemR.drawable.graphic_yapp_logo),
                    stringResource(DesignSystemR.string.attendance_home_title),
                    Modifier.size(width = 80.dp, height = 30.dp),
                )
            },
        )
        BoxWithConstraints(Modifier.weight(1f)) {
            val minHeight = maxHeight
            YappPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = minHeight)
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(-SessionCardHeaderOverlap)) {
                        if (afterpartyBanner != null || teamVerificationBanner != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                afterpartyBanner?.invoke()
                                teamVerificationBanner?.invoke()
                            }
                        }
                        Box {
                            teamSessionCard?.invoke() ?: HomeSessionCard(
                                state = state,
                                now = now,
                                onAttendanceClick = onAttendanceClick,
                                attendanceResult = attendanceResult,
                                isActiveStaff = isActiveStaff,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HomeQuickActions(
                        onSessionsClick = onSessionsClick,
                        onReportClick = onReportClick,
                        showReportTip = showReportTip,
                        showTeamPhotoUploadTip = showTeamPhotoUploadTip,
                        showReportAction = !isActiveStaff,
                    )
                    Spacer(Modifier.height(40.dp))
                    Box(Modifier.weight(1f).fillMaxWidth().heightIn(min = 220.dp)) {
                        Column(
                            Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            YappText(
                                stringResource(DesignSystemR.string.home_week_notices),
                                YappTypography.scaleT6Bold,
                                YappHomeColor.text,
                            )
                            HomeNoticeContent(
                                noticeState,
                                onNoticeClick,
                                Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

private val SessionCardHeaderOverlap = 12.dp
