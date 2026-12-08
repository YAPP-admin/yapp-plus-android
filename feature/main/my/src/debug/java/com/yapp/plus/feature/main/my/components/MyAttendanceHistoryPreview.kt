package com.yapp.plus.feature.main.my.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.main.my.MyPreviewData
import com.yapp.plus.feature.main.my.model.MyAttendanceStatus

@Preview(widthDp = 393, heightDp = 702)
@Composable
private fun MyAttendanceHistoryPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        MyAttendanceHistory(MyPreviewData.history, showAbsenceWarning = true, onLoadMore = {})
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun MyHistoryRowMultipleStatusesPreview() {
    YappTheme {
        MyHistoryRow(MyPreviewData.history.items.first { it.statuses.size > 1 })
    }
}

@Preview(showBackground = true)
@Composable
private fun MyAttendanceBadgePreview() {
    YappTheme { MyAttendanceBadge(MyAttendanceStatus.UnexcusedEarlyLeaveThreeHours) }
}
