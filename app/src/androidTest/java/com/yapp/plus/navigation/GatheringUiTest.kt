package com.yapp.plus.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringParticipant
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.gathering.model.GatheringWeek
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
            YappTheme {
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
            YappTheme {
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
                                        null,
                                    ),
                                ),
                            ),
                        weeks = listOf(GatheringWeek(1, true), GatheringWeek(2, false)),
                        canWrite = true,
                        activity = GatheringPageState(items = emptyList(), isLoaded = true),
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
        capture("gathering-participants")
        compose.onNodeWithText("활동 인증").performClick()
        compose.onNodeWithText("인증하기").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("활동 인증 등록은 아직 준비 중이에요.").assertIsDisplayed()
        capture("gathering-activity")
    }

    @Test fun deletionConfirmationCanCancelAndConfirm() {
        var deleted = 0
        compose.setContent {
            YappTheme {
                GatheringPostScreen(
                    GatheringPostState(
                        post = post,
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
        compose.onNodeWithText("삭제").performScrollTo().performClick()
        compose.onNodeWithText("인증 게시물을 삭제할까요?").assertIsDisplayed()
        capture("gathering-delete")
        compose.onNodeWithText("취소").performClick()
        compose.runOnIdle { assertEquals(0, deleted) }
        compose.onNodeWithText("삭제").performClick()
        compose.onAllNodesWithText("삭제").onLast().performClick()
        compose.runOnIdle { assertEquals(1, deleted) }
    }

    @Test fun commentFailureKeepsPostAndRetriesIndependently() {
        var retries = 0
        compose.setContent {
            YappTheme {
                GatheringPostScreen(
                    GatheringPostState(
                        post = post,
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
        compose.onNodeWithText("다시 시도").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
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
