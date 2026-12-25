package com.yapp.plus.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.di.AuthE2ETestEntryPoint
import com.yapp.plus.testing.NavigationTestActivity
import dagger.hilt.android.EntryPointAccessors
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.request.request
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class TeamVerificationGalleryUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<NavigationTestActivity>()

    @Test
    fun opensSelectedPhotoViewerAndEmptyFeed() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val image = "android.resource://${context.packageName}/${R.drawable.graphic_none}"
        val expires = Instant.now().plusSeconds(300)

        fun thumbnail(
            id: Long,
            name: String,
        ) = """{"photoId":$id,"teamId":$id,"teamName":"$name",
                "imageUrl":"$image","imageUrlExpiresAt":"$expires"}"""

        fun post(
            id: Long,
            name: String,
        ) = """{"photoId":$id,"teamId":$id,"teamName":"$name","uploader":null,
                "uploadedTime":"12.25 14:00","attendedCount":2,"teamMemberCount":2,
                "imageUrl":"$image","imageUrlExpiresAt":"$expires"}"""
        val fake =
            HttpClient(
                MockEngine { request ->
                    val body =
                        when {
                            request.url.encodedPath.endsWith("/generations/current/sessions") ->
                                """{"generationId":29,"generationNumber":29,"sessions":[]}"""
                            request.url.encodedPath.endsWith("/sessions/current-week/team-attendance-photos") ->
                                """{"sessionId":7,"sessionName":"7주차","approvedTeamCount":2,
                            "totalTeamCount":2,"teams":[]}"""
                            request.url.encodedPath.endsWith("/generations/29/team-attendance-photos") ->
                                """{"sessions":[
                            {"sessionId":7,"title":"7주차 팀 세션",
                             "photos":[${thumbnail(1, "첫번째팀")},${thumbnail(2, "두번째팀")}]},
                            {"sessionId":8,"title":"8주차 팀 세션","photos":[]}]}"""
                            request.url.encodedPath.endsWith("/sessions/7/team-attendance-photos/feed") ->
                                """{"sessionId":7,"sessionTitle":"7주차 팀 세션",
                            "items":[${post(1, "첫번째팀")},${post(2, "두번째팀")}]}"""
                            request.url.encodedPath.endsWith("/sessions/8/team-attendance-photos/feed") ->
                                """{"sessionId":8,"sessionTitle":"8주차 팀 세션","items":[]}"""
                            else -> error("Unexpected request: ${request.url.encodedPath}")
                        }
                    respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                },
            ) { install(ContentNegotiation) { json() } }
        val entry = EntryPointAccessors.fromApplication(context, AuthE2ETestEntryPoint::class.java)
        val activeFake = AtomicReference<HttpClient?>(fake)
        entry.authenticatedClient().plugin(HttpSend).intercept { request ->
            val current = activeFake.get() ?: return@intercept execute(request)
            current.request(request).call
        }
        lateinit var navController: NavHostController
        try {
            compose.setContent {
                YappTheme {
                    navController = rememberNavController()
                    AppNavHost(
                        onExit = {},
                        startDestination = AppNavigationDestination.TeamVerifications,
                        navController = navController,
                    )
                }
            }
            waitForText("두번째팀")
            compose.onNodeWithText("두번째팀").assertIsDisplayed().performClick()
            compose.onNodeWithText("7주차 인증").assertIsDisplayed()
            compose.runOnIdle {
                val destination =
                    navController.currentBackStackEntry?.toRoute<AppNavigationDestination.TeamVerificationFeed>()
                assertEquals(2L, destination?.photoId)
            }
            waitForText("두번째팀")
            compose.onNodeWithText("두번째팀").assertIsDisplayed()
            compose.onAllNodesWithContentDescription("제출된 팀 출석 사진")[0].performClick()
            compose.onNodeWithContentDescription("닫기").assertIsDisplayed().performClick()
            Espresso.pressBack()
            compose.onNodeWithText("8주차 팀 세션").assertIsDisplayed().performClick()
            waitForText("표시할 수 있는 사진이 없어요.")
            compose.onNodeWithText("표시할 수 있는 사진이 없어요.").assertIsDisplayed()
        } finally {
            activeFake.set(null)
            fake.close()
        }
    }

    @Test
    fun backgroundReturnRefreshesExpiredPhotoWithoutShowingUnavailable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val image = "android.resource://${context.packageName}/${R.drawable.graphic_none}"
        val firstExpiry = AtomicReference(Instant.now().plusSeconds(8))
        val sessionsCalls = AtomicInteger()
        val recoveryGate = CompletableDeferred<Unit>()
        val fake =
            HttpClient(
                MockEngine { request ->
                    val body =
                        when {
                            request.url.encodedPath.endsWith("/generations/current/sessions") ->
                                """{"generationId":29,"generationNumber":29,"sessions":[]}"""
                            request.url.encodedPath.endsWith("/sessions/current-week/team-attendance-photos") ->
                                """{"sessionId":7,"sessionName":"7주차","approvedTeamCount":1,
                                    "totalTeamCount":1,"teams":[]}"""
                            request.url.encodedPath.endsWith("/generations/29/team-attendance-photos") -> {
                                val first = sessionsCalls.incrementAndGet() == 1
                                val expires =
                                    if (first) {
                                        firstExpiry.set(Instant.now().plusSeconds(10))
                                        firstExpiry.get()
                                    } else {
                                        recoveryGate.await()
                                        Instant.now().plusSeconds(300)
                                    }
                                """{"sessions":[{"sessionId":7,"title":"7주차 팀 세션","photos":[
                                    {"photoId":1,"teamId":1,"teamName":"복귀팀","imageUrl":"$image",
                                     "imageUrlExpiresAt":"$expires"}]}]}"""
                            }
                            else -> error("Unexpected request: ${request.url.encodedPath}")
                        }
                    respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                },
            ) { install(ContentNegotiation) { json() } }
        val entry = EntryPointAccessors.fromApplication(context, AuthE2ETestEntryPoint::class.java)
        val activeFake = AtomicReference<HttpClient?>(fake)
        entry.authenticatedClient().plugin(HttpSend).intercept { request ->
            val current = activeFake.get() ?: return@intercept execute(request)
            current.request(request).call
        }
        try {
            compose.setContent {
                YappTheme {
                    AppNavHost(
                        onExit = {},
                        startDestination = AppNavigationDestination.TeamVerifications,
                        navController = rememberNavController(),
                    )
                }
            }
            waitForText("복귀팀")
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.onAllNodesWithContentDescription("제출된 팀 출석 사진").fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals(1, sessionsCalls.get())
            compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
            val waitMillis =
                java.time.Duration
                    .between(Instant.now(), firstExpiry.get())
                    .toMillis()
                    .coerceAtLeast(0) + 200
            Thread.sleep(waitMillis)
            compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
            compose.waitUntil(timeoutMillis = 5_000) { sessionsCalls.get() == 2 }
            compose.onNodeWithText("사진을 확인할 수 없어요.").assertDoesNotExist()
            compose.onNodeWithContentDescription("제출된 팀 출석 사진").assertDoesNotExist()

            recoveryGate.complete(Unit)
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.onAllNodesWithContentDescription("제출된 팀 출석 사진").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText("사진을 확인할 수 없어요.").assertDoesNotExist()
            assertEquals(2, sessionsCalls.get())
        } finally {
            recoveryGate.complete(Unit)
            activeFake.set(null)
            fake.close()
        }
    }

    private fun waitForText(value: String) {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
