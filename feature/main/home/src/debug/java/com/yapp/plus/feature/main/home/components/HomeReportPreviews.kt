package com.yapp.plus.feature.main.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappHomeColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.attendance.AttendanceReportType
import com.yapp.plus.feature.main.home.model.HomeInteractionUiState
import com.yapp.plus.feature.main.home.model.HomeSheet

@Preview(widthDp = 393, showBackground = true)
@Composable
fun HomeReportTypePreview() {
    HomeReportPreview(
        HomeInteractionUiState(
            sheet = HomeSheet.ReportType,
            reportType = AttendanceReportType.LATE,
        ),
        selectedTypes = setOf(AttendanceReportType.LATE, AttendanceReportType.EARLY_LEAVE),
    )
}

@Preview(widthDp = 393, showBackground = true)
@Composable
fun HomeReportReasonPreview() = HomeReportReasonPreviewContent("개인 일정")

@Preview(widthDp = 393, showBackground = true)
@Composable
fun HomeReportReasonEmptyPreview() = HomeReportReasonPreviewContent("")

@Preview(widthDp = 393, showBackground = true)
@Composable
private fun HomeReportReasonMultilinePreview() = HomeReportReasonPreviewContent("교통 지연으로\n지각 예정입니다")

@Composable
private fun HomeReportReasonPreviewContent(reason: String) {
    HomeReportPreview(
        HomeInteractionUiState(
            sheet = HomeSheet.ReportReason,
            reportType = AttendanceReportType.EARLY_LEAVE,
            reportReason = reason,
        ),
    )
}

@Composable
fun HomeReportPreview(
    state: HomeInteractionUiState,
    onTypeSelected: (AttendanceReportType) -> Unit = {},
    onReasonChanged: (String) -> Unit = {},
    onConfirm: () -> Unit = {},
    selectedTypes: Set<AttendanceReportType> = setOfNotNull(state.reportType),
) {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeReportSheet(
            state,
            onTypeSelected,
            onReasonChanged,
            onConfirm,
            Modifier.padding(20.dp),
            selectedTypes = selectedTypes,
        )
    }
}

@Preview(widthDp = 353, showBackground = true)
@Composable
private fun HomeReportOptionPreview() {
    YappTheme { HomeReportOption(AttendanceReportType.LATE, true, {}) }
}

@Preview(widthDp = 353, showBackground = true)
@Composable
private fun HomeReportOptionUnselectedPreview() {
    YappTheme { HomeReportOption(AttendanceReportType.LATE, false, {}) }
}

@Preview(widthDp = 353, showBackground = true)
@Composable
private fun HomeReportReasonFieldPreview() {
    YappTheme { HomeReportReasonField("", {}) }
}

@Preview(name = "Report submitted", widthDp = 393, heightDp = 320, showBackground = true)
@Composable
private fun HomeReportConfirmationPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(YappHomeColor.background)
                    .safeDrawingPadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            HomeReportConfirmation(onDismiss = {})
        }
    }
}
