package com.yapp.plus.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringComment
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringParticipant
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.gathering.model.GatheringWeek
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.feature.community.gathering.GatheringDetailScreen
import com.yapp.plus.feature.community.gathering.GatheringDetailState
import com.yapp.plus.feature.community.gathering.GatheringListScreen
import com.yapp.plus.feature.community.gathering.GatheringListState
import com.yapp.plus.feature.community.gathering.GatheringPageState
import com.yapp.plus.feature.community.gathering.GatheringPostScreen
import com.yapp.plus.feature.community.gathering.GatheringPostState
import com.yapp.plus.testing.NavigationTestActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class GatheringUiTest {
    @get:Rule val compose = createAndroidComposeRule<NavigationTestActivity>()
    private val card =
        GatheringCard(
            1,
            "iOS 아키텍처 소모임",
            "TCA로 사이드 프로젝트 리팩터링",
            null,
            "2026-12-21T12:00:00Z",
            false,
            4,
            5,
        )
    private val post =
        GatheringPost(
            7,
            6,
            "2026-12-21T13:40:00Z",
            3,
            "최야뿌",
            null,
            "각자 리팩터링한 코드 리뷰했어요.",
            emptyList(),
            3,
            4,
            3,
            false,
        )

    @Test fun listOpensSelectedGatheringAndSwitchesFilter() {
        var opened: Long? = null
        var filter: GatheringFilter? = null
        compose.setContent {
            TestScreen {
                GatheringListScreen(
                    GatheringListState(
                        page =
                            GatheringPageState(
                                items = listOf(card),
                                isLoaded = true,
                            ),
                    ),
                    { filter = it },
                    {},
                    {},
                    { opened = it },
                )
            }
        }
        compose.onNodeWithText(card.title).assertIsDisplayed()
        capture("gathering-list")
        compose.onNodeWithText(card.title).performClick()
        compose.runOnIdle { assertEquals(1L, opened) }
        compose.onNodeWithText("전체").performClick()
        compose.runOnIdle { assertEquals(GatheringFilter.ALL, filter) }
    }

    @Test fun detailShowsParticipantsAndReadOnlyRegistration() {
        compose.setContent {
            var activity by remember { mutableStateOf(false) }
            TestScreen {
                GatheringDetailScreen(
                    GatheringDetailState(
                        participants =
                            GatheringParticipants(
                                1,
                                card.title,
                                card.subtitle,
                                null,
                                4,
                                5,
                                listOf(
                                    GatheringParticipant(
                                        "정야뿌",
                                        true,
                                        33,
                                        UserPosition.MOBILE,
                                    ),
                                ),
                            ),
                        weeks = (1..6).map { GatheringWeek(it, it != 2 && it != 6) },
                        canWrite = true,
                        activity =
                            GatheringPageState(
                                items =
                                    listOf(
                                        post,
                                        post.copy(id = 6, authorName = "김야뿌"),
                                        post.copy(id = 5, week = 5, authorName = "이야뿌"),
                                    ),
                                isLoaded = true,
                            ),
                    ),
                    activity,
                    { activity = it },
                    {},
                    {},
                    {},
                    {},
                    {},
                    {},
                )
            }
        }
        compose.onNodeWithText("정야뿌").assertIsDisplayed()
        compose.onNodeWithText("소모임장").assertIsDisplayed()
        compose.onNodeWithText("33기").assertIsDisplayed()
        capture("gathering-participants")
        compose.onNodeWithText("활동 인증").performClick()
        compose.onNodeWithText("1주").assertIsDisplayed()
        compose.onNodeWithText("이번 주").assertIsDisplayed()
        compose.onNodeWithText("6주차").assertIsDisplayed()
        capture("gathering-activity")
        val list = compose.onNode(hasScrollToIndexAction())
        list.performScrollToNode(hasText("5주차"))
        compose.onNodeWithText("6주차").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("김야뿌").assertIsDisplayed()
        compose.onNodeWithText("5주차").assertIsDisplayed()
        capture("gathering-weeks")
        list.performScrollToNode(hasText("인증하기"))
        compose.onNodeWithText("인증하기").assertIsNotEnabled()
        compose.onNodeWithText("활동 인증 등록은 아직 준비 중이에요.").assertIsDisplayed()
    }

    @Test fun deletionConfirmationCanCancelAndConfirm() {
        var deleted = 0
        val now = Instant.now()

        fun comment(
            id: Long,
            name: String,
            body: String,
            secondsAgo: Long,
        ) = GatheringComment(id, 2, name, null, body, now.minusSeconds(secondsAgo).toString(), false)

        val comments =
            listOf(
                comment(1, "정야뿌", "오늘 코드 리뷰 진짜 도움 됐어요!", 65),
                comment(2, "이야뿌", "다음 주 발제 제가 할게요", 7400),
                comment(3, "강야뿌", "노션 정리 공유 부탁드려요", 90000),
            )
        compose.setContent {
            TestScreen {
                GatheringPostScreen(
                    GatheringPostState(
                        post = post,
                        comments = GatheringPageState(items = comments, isLoaded = true),
                        userId = 3,
                        canWrite = true,
                    ),
                    {},
                    {},
                    {},
                    {},
                    {},
                    { deleted++ },
                    {},
                    {},
                )
            }
        }
        compose.onNodeWithText("1분 전").assertIsDisplayed()
        compose.onNodeWithText("2시간 전").assertIsDisplayed()
        compose.onNodeWithText("1일 전").assertIsDisplayed()
        compose.onNodeWithText("6주차").assertIsDisplayed()
        compose.onNodeWithText("삭제").assertDoesNotExist()
        capture("gathering-post")
        compose.onNodeWithContentDescription("더보기").performClick()
        compose.onNodeWithText("삭제").assertIsDisplayed()
        capture("gathering-menu")
        compose.onNodeWithText("삭제").performClick()
        compose.onNodeWithText("활동 인증을 삭제할까요?").assertIsDisplayed()
        compose.onNodeWithText("삭제한 게시물은 되돌릴 수 없어요.").assertIsDisplayed()
        capture("gathering-delete")
        compose.onNodeWithText("취소").performClick()
        compose.runOnIdle { assertEquals(0, deleted) }
        compose.onNodeWithContentDescription("더보기").performClick()
        compose.onNodeWithText("삭제").performClick()
        compose.onNodeWithText("삭제").performClick()
        compose.runOnIdle { assertEquals(1, deleted) }
    }

    @Test fun commentFailureKeepsPostAndRetriesIndependently() {
        var retries = 0
        compose.setContent {
            TestScreen {
                GatheringPostScreen(
                    GatheringPostState(
                        post = post,
                        userId = 2,
                        canWrite = true,
                        comments = GatheringPageState(failure = GatheringFailure.Unavailable),
                    ),
                    {},
                    {},
                    { retries++ },
                    {},
                    {},
                    {},
                    {},
                    {},
                )
            }
        }
        compose.onNodeWithText(post.body!!).assertIsDisplayed()
        compose.onNodeWithContentDescription("더보기").assertDoesNotExist()
        compose.onNodeWithText("다시 시도").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Composable
    private fun TestScreen(content: @Composable () -> Unit) {
        YappTheme { Box(Modifier.systemBarsPadding()) { content() } }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        val automation =
            androidx.test.platform.app.InstrumentationRegistry
                .getInstrumentation()
                .uiAutomation
        automation.waitForIdle(CAPTURE_QUIET_WINDOW_MS, CAPTURE_TIMEOUT_MS)
        val bitmap = checkNotNull(automation.takeScreenshot())
        java.io.File(compose.activity.cacheDir, "$name.png").outputStream().use {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}

private const val CAPTURE_QUIET_WINDOW_MS = 300L
private const val CAPTURE_TIMEOUT_MS = 5_000L
