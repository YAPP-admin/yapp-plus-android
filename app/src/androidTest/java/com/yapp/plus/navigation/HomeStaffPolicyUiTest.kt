package com.yapp.plus.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.feature.home.HomeScreen
import com.yapp.plus.testing.NavigationTestActivity
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

@ComposeSmoke
class HomeStaffPolicyUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<NavigationTestActivity>()

    @Test
    fun staffSeesScheduleButNotAttendanceOrReportActions() {
        compose.setContent {
            YappTheme {
                HomeScreen(
                    state =
                        AttendanceUiState.Content(
                            CurrentWeekSessionUiModel(
                                name = "개발 세션",
                                startTimeLabel = "오후 2시",
                                location = "DMC 첨단산업센터",
                                attendanceStatus = AttendanceStatusUiModel.NotEligible,
                                sessionId = 1,
                                sessionDate = LocalDate.of(2026, 12, 26),
                                startTime = LocalTime.of(14, 0),
                                type = SessionType.REGULAR,
                            ),
                        ),
                    isActiveStaff = true,
                    showReportTip = false,
                )
            }
        }
        compose.onNodeWithText("운영진은 앱 출석 대상이 아니에요").assertIsDisplayed()
        compose.onNodeWithText("전체 세션").assertIsDisplayed()
        compose.onNodeWithText("출석하기").assertDoesNotExist()
        compose.onNodeWithText("출결 보고").assertDoesNotExist()
    }
}
