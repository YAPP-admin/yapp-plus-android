package com.yapp.plus.feature.my

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.state.YappLoadError
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.feature.my.components.MyAttendanceHistory
import com.yapp.plus.feature.my.components.MyRequestState
import com.yapp.plus.feature.my.model.MyAttendanceHistoryState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
fun MyAttendanceHistoryScreen(
    state: MyAttendanceHistoryState,
    onBack: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    absentCount: Int? = null,
    isScreenLoading: Boolean = false,
    onRetry: () -> Unit = {},
) {
    Column(modifier.fillMaxSize().background(YappMainColor.surface)) {
        YappDetailHeader(
            title = stringResource(DesignSystemR.string.my_attendance_history_title),
            backDescription = stringResource(DesignSystemR.string.my_back),
            onBack = onBack,
        )
        val visibleState = if (isScreenLoading) MyAttendanceHistoryState.Loading else state
        when (visibleState) {
            MyAttendanceHistoryState.NotRequested, MyAttendanceHistoryState.Loading ->
                MyRequestState(
                    message = stringResource(DesignSystemR.string.my_attendance_history_loading),
                    isLoading = true,
                )
            MyAttendanceHistoryState.Error ->
                YappLoadError(
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
            is MyAttendanceHistoryState.Content ->
                MyAttendanceHistory(
                    state = visibleState,
                    showAbsenceWarning =
                        absentCount != null && absentCount >= ABSENCE_WARNING_COUNT,
                    onLoadMore = onLoadMore,
                )
        }
    }
}

private const val ABSENCE_WARNING_COUNT = 10
