package com.yapp.plus.feature.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.attendance.model.AttendanceReportType
import java.time.Instant

@Preview(showBackground = true)
@Composable
fun HomeSubmittedReportPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSubmittedReportSheet(
            types = setOf(AttendanceReportType.LATE, AttendanceReportType.EARLY_LEAVE),
            reason = "병원 진료 후 바로 출발할게요.",
            submittedAt = Instant.parse("2026-12-25T03:00:00Z"),
            onEdit = {},
        )
    }
}

@Preview(name = "Submitted report without reason", showBackground = true)
@Composable
fun HomeSubmittedReportLegacyPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeSubmittedReportSheet(
            types = setOf(AttendanceReportType.LATE, AttendanceReportType.EARLY_LEAVE),
            reason = null,
            submittedAt = Instant.parse("2026-12-25T03:00:00Z"),
            onEdit = {},
        )
    }
}
