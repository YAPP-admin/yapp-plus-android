package com.yapp.plus.navigation

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.feature.board.BoardScreen
import com.yapp.plus.feature.board.model.BoardCategory
import com.yapp.plus.feature.board.model.BoardNoticeUiModel
import com.yapp.plus.feature.board.model.NoticeUiState
import com.yapp.plus.feature.home.HomeScreen
import com.yapp.plus.feature.home.components.HomeReportReasonPreview
import com.yapp.plus.feature.home.components.HomeReportTypePreview
import com.yapp.plus.feature.home.components.HomeSubmittedReportLegacyPreview
import com.yapp.plus.feature.home.components.HomeSubmittedReportPreview
import com.yapp.plus.feature.home.model.HomeNoticeUiState
import com.yapp.plus.feature.login.components.LoginErrorDialog
import com.yapp.plus.feature.my.MyScreen
import com.yapp.plus.feature.my.model.MyProfileUiModel
import com.yapp.plus.feature.my.model.MyProfileUiState
import com.yapp.plus.feature.my.model.MyUiState
import com.yapp.plus.feature.schedule.ScheduleScreen
import com.yapp.plus.feature.schedule.model.ScheduleUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

@ComposeSmoke
class ConnectedApisUiTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun boardOpensServerDetailAndRequiresReadConfirmation() {
        val notice =
            BoardNoticeUiModel(
                7,
                "세션 안내",
                "**중요한 공지**\n\n이번 주 세션 안내입니다.",
                BoardCategory.Session,
                "2026.10.30 (금)",
                readCount = 12,
            )
        var detail by mutableStateOf<NoticeUiState<BoardNoticeUiModel>?>(null)
        var confirmations = 0
        composeRule.setContent {
            YappTheme(darkTheme = false, dynamicColor = false) {
                BoardScreen(
                    notices = NoticeUiState.Content(listOf(notice)),
                    detail = detail,
                    onNoticeClick = { detail = NoticeUiState.Content(notice) },
                    onMarkRead = {
                        confirmations++
                        detail =
                            NoticeUiState.Content(notice.copy(isRead = true, readCount = 13))
                    },
                )
            }
        }
        composeRule.onNodeWithText("세션 안내").performClick()
        composeRule.runOnIdle { assertEquals(0, confirmations) }
        composeRule.onNodeWithText("확인하기").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, confirmations) }
        composeRule.onNodeWithText("확인했어요").assertIsDisplayed()
        screenshot("notice-detail")
    }

    @Test fun failedNoticeQueryForwardsRetryClick() {
        var retries = 0
        composeRule.setContent {
            YappTheme {
                BoardScreen(
                    notices = NoticeUiState.Error,
                    onRetryDetail = { retries++ },
                )
            }
        }
        composeRule.onNodeWithText("앗, 오류가 발생했어요!").assertIsDisplayed()
        composeRule.onNodeWithText("잠시 후 다시 시도해 주세요.").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(0, retries) }
        composeRule.onNodeWithText("다시 시도").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun failedNoticeDetailShowsSharedErrorAndRetries() {
        var retries = 0
        composeRule.setContent {
            YappTheme {
                BoardScreen(
                    detail = NoticeUiState.Error,
                    detailCategory = BoardCategory.Assignment,
                    onRetryDetail = { retries++ },
                )
            }
        }
        composeRule.onNodeWithText("과제").assertIsDisplayed()
        composeRule.onNodeWithText("앗, 오류가 발생했어요!").assertIsDisplayed()
        composeRule.onNodeWithText("잠시 후 다시 시도해 주세요.").assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
        screenshot("notice-detail-error")
    }

    @Test fun failedScheduleQueryShowsSharedErrorAndRetries() {
        var retries = 0
        composeRule.setContent {
            YappTheme {
                ScheduleScreen(
                    state = ScheduleUiState.Error,
                    onRetry = { retries++ },
                )
            }
        }
        composeRule.onNodeWithText("앗, 오류가 발생했어요!").assertIsDisplayed()
        composeRule.onNodeWithText("잠시 후 다시 시도해 주세요.").assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
        screenshot("schedule-error")
    }

    @Test fun failedHomeQueriesKeepSeparateErrorMessages() {
        composeRule.setContent {
            YappTheme {
                HomeScreen(state = AttendanceUiState.Error, noticeState = HomeNoticeUiState.Error)
            }
        }
        composeRule
            .onNodeWithText("이번 주 세션을 불러오지 못했어요")
            .assertIsDisplayed()
        composeRule.onNodeWithText("공지를 불러오지 못했어요").assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").assertDoesNotExist()
    }

    @Test fun loginFailureCanBeReportedAndClosed() {
        var showError by mutableStateOf(true)
        var reportCount = 0
        composeRule.setContent {
            YappTheme {
                if (showError) {
                    LoginErrorDialog(
                        onDismiss = { showError = false },
                        onReport = { reportCount++ },
                    )
                }
            }
        }
        val title = composeRule.onNodeWithText("앗, 예기치 못한 오류가 발생했어요!")
        title.assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").assertDoesNotExist()
        composeRule.onNodeWithText("제보하기").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, reportCount) }
        composeRule.onNodeWithText("닫기").performClick()
        title.assertDoesNotExist()
    }

    @Test fun reportTypeMatchesFigmaOptions() {
        composeRule.setContent { HomeReportTypePreview() }
        composeRule.onNodeWithText("지각").assertIsDisplayed()
        composeRule.onNodeWithText("조퇴").assertIsDisplayed()
        composeRule.onNodeWithText("결석").assertIsDisplayed()
        screenshot("report-type")
    }

    @Test fun reportReasonShowsServerLengthLimit() {
        composeRule.setContent { HomeReportReasonPreview() }
        composeRule.onNodeWithText("조퇴 사유를 입력해 주세요").assertIsDisplayed()
        composeRule.onNodeWithText("5 / 30").assertIsDisplayed()
        screenshot("report-reason")
    }

    @Test fun submittedReportShowsTheServerTypeAndOriginalReason() {
        composeRule.setContent { HomeSubmittedReportPreview() }
        composeRule.onNodeWithText("보고한 출결 사유예요").assertIsDisplayed()
        composeRule.onNodeWithText("지각").assertIsDisplayed()
        composeRule.onNodeWithText("병원 진료 후 바로 출발할게요.").assertIsDisplayed()
        composeRule.onNodeWithText("조퇴").assertIsDisplayed()
        composeRule.onNodeWithText("2026.12.25 12:00").assertIsDisplayed()
        composeRule.onNodeWithText("다시 보고하기").assertIsDisplayed()
        screenshot("submitted-report")
    }

    @Test fun submittedReportWithLegacyMissingReasonShowsDash() {
        composeRule.setContent { HomeSubmittedReportLegacyPreview() }
        composeRule.onNodeWithText("보고한 출결 사유예요").assertIsDisplayed()
        composeRule.onNodeWithText("—").assertIsDisplayed()
    }

    @Test fun myDisplaysSavedNameWithoutInventingMembership() {
        composeRule.setContent {
            YappTheme {
                MyScreen(
                    state =
                        MyUiState(
                            profile = MyProfileUiState.Content(MyProfileUiModel("서버 이름")),
                        ),
                )
            }
        }
        composeRule.onNodeWithText("서버 이름").assertIsDisplayed()
        composeRule.onNodeWithText("활동회원").assertDoesNotExist()
        composeRule.onNodeWithText("28기").assertDoesNotExist()
        screenshot("my-name")
    }

    private fun screenshot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val directory = File(instrumentation.targetContext.cacheDir, "api-161").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
