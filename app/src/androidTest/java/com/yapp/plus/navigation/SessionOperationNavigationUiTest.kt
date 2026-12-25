package com.yapp.plus.navigation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.network.auth.Tokens
import com.yapp.plus.di.AuthE2ETestEntryPoint
import com.yapp.plus.testing.NavigationTestActivity
import dagger.hilt.android.EntryPointAccessors
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.plugins.plugin
import io.ktor.client.request.get
import io.ktor.client.request.request
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class SessionOperationNavigationUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<NavigationTestActivity>()

    @Test
    fun logoutSuccessClearsMainBackStackAndShowsLogin() {
        assertSessionOperationReturnsToLogin(isLogout = true)
    }

    @Test
    fun withdrawalSuccessClearsMainBackStackAndShowsLogin() {
        assertSessionOperationReturnsToLogin(isLogout = false)
    }

    @Test
    fun settingsLoadsNotificationChoiceThroughAppRoute() {
        composeRule.setContent {
            YappTheme {
                MainTabScaffold(initialTab = MainTab.My)
            }
        }
        composeRule.onNodeWithContentDescription("설정").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("알림") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("알림").assertIsEnabled()
        composeRule.onNodeWithText("알림 설정을 불러오고 있어요").assertDoesNotExist()
        Espresso.pressBack()
        composeRule.onNodeWithText("마이페이지").assertIsDisplayed()
    }

    @Test
    fun historyRestoresWithoutTabsAndSystemBackReturnsToMy() {
        withAuthResponses { _, _ ->
            val restoration = StateRestorationTester(composeRule)
            restoration.setContent {
                YappTheme {
                    MainTabScaffold(initialTab = MainTab.My)
                }
            }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodes(hasText("출석 내역")).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("MY").assertIsDisplayed()
            composeRule.onNodeWithText("출석 내역").performClick()
            composeRule.onNodeWithText("MY").assertDoesNotExist()
            restoration.emulateSavedInstanceStateRestore()
            composeRule.onNodeWithContentDescription("마이페이지로 돌아가기").assertIsDisplayed()
            composeRule.onNodeWithText("MY").assertDoesNotExist()
            Espresso.pressBack()
            composeRule.onNodeWithText("마이페이지").assertIsDisplayed()
            composeRule.onNodeWithText("MY").assertIsDisplayed()
        }
    }

    @Test
    fun splashOpensLoginWithoutStoredTokens() {
        withAuthResponses { entryPoint, _ ->
            runBlocking { entryPoint.tokenStore().updateTokens(null) }
            composeRule.setContent {
                YappTheme { AppNavigationRoute(onExit = { hasExited = true }) }
            }
            assertReturnsToLogin()
        }
    }

    @Test
    fun rejectedRenewalReturnsToLoginAndClearsMainBackStack() {
        withAuthResponses { entryPoint, _ ->
            composeRule.setContent {
                YappTheme { AppNavigationRoute(onExit = { hasExited = true }) }
            }
            awaitMemberHome()
            val failure =
                runBlocking {
                    runCatching {
                        entryPoint.authenticatedClient().get("auth-probe") { expectSuccess = false }
                    }.exceptionOrNull()
                }
            assertTrue(
                "Expected renewal rejection, request failure type: ${failure?.javaClass?.simpleName}",
                entryPoint.tokenStore().refreshRejected.value,
            )
            assertReturnsToLogin()
        }
    }

    @Test
    fun clearingTokensWithoutARejectedRenewalDoesNotNavigate() {
        withAuthResponses { entryPoint, _ ->
            composeRule.setContent {
                YappTheme { AppNavigationRoute(onExit = {}) }
            }
            awaitMemberHome()
            runBlocking { entryPoint.tokenStore().updateTokens(null) }
            composeRule.onNodeWithText("MY").assertIsDisplayed()
            composeRule.onNodeWithText("구글로 계속하기").assertDoesNotExist()
        }
    }

    @Test
    fun deniedRestoredSessionNeverOpensHomeOrPendingPush() {
        withAuthResponses(approvalDenied = true) { _, _ ->
            composeRule.setContent {
                YappTheme {
                    AppNavigationRoute(onExit = {}, pushPostId = 42)
                }
            }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule
                    .onAllNodes(hasText("가입 승인 상태를 확인하지 못했어요"))
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            composeRule.onNodeWithText("가입 승인 상태를 확인하지 못했어요").assertIsDisplayed()
            composeRule.onNodeWithText("MY").assertDoesNotExist()
            composeRule.onNodeWithText("게시판").assertDoesNotExist()
            composeRule.onNodeWithText("다시 로그인하여 승인 상태 확인하기").performClick()
            composeRule.onNodeWithText("구글로 계속하기").assertIsDisplayed()
            composeRule.onNodeWithText("MY").assertDoesNotExist()
        }
    }

    @Test
    fun approvalRevocationHidesAnOpenMemberScreen() {
        withAuthResponses { entryPoint, _ ->
            composeRule.setContent {
                YappTheme { AppNavigationRoute(onExit = {}) }
            }
            awaitMemberHome()
            runBlocking {
                entryPoint.authenticatedClient().get("approval-probe") { expectSuccess = false }
            }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule
                    .onAllNodes(hasText("가입 승인 상태를 확인하지 못했어요"))
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            composeRule.onNodeWithText("가입 승인 상태를 확인하지 못했어요").assertIsDisplayed()
            composeRule.onNodeWithText("MY").assertDoesNotExist()
        }
    }

    private fun awaitMemberHome() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("MY")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("MY").assertIsDisplayed()
    }

    private var hasExited = false

    private fun assertSessionOperationReturnsToLogin(isLogout: Boolean) {
        withAuthResponses { _, completedRequests ->
            composeRule.setContent {
                YappTheme {
                    AppNavigationRoute(
                        onExit = { hasExited = true },
                        modifier = Modifier.safeDrawingPadding(),
                    )
                }
            }
            awaitMemberHome()
            composeRule.onNodeWithText("MY").performClick()
            composeRule.onNodeWithContentDescription("설정").performClick()
            if (isLogout) {
                confirmLogout()
            } else {
                composeRule.onNodeWithText("회원 탈퇴").performClick()
                composeRule.onNodeWithText("탈퇴하기").performClick()
            }
            assertReturnsToLogin()
            assertEquals(1, completedRequests.get())
        }
    }

    private fun assertReturnsToLogin() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("구글로 계속하기")).fetchSemanticsNodes().isNotEmpty()
        }
        Espresso.pressBack()
        composeRule.runOnIdle { assertTrue(hasExited) }
    }

    private fun withAuthResponses(
        approvalDenied: Boolean = false,
        block: (AuthE2ETestEntryPoint, AtomicInteger) -> Unit,
    ) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entryPoint = EntryPointAccessors.fromApplication(context, AuthE2ETestEntryPoint::class.java)
        val completedRequests = AtomicInteger()
        val engine =
            MockEngine { request ->
                val path = request.url.encodedPath
                when {
                    path.endsWith("/approval-probe") ||
                        (path.endsWith("/users/me/notifications") && approvalDenied) ->
                        respond(
                            """{"code":"MEMBER_APPROVAL_REQUIRED"}""",
                            HttpStatusCode.Forbidden,
                            headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    path.endsWith("/auth-probe") || path.endsWith("/auth/session-renewals") ->
                        respond("", HttpStatusCode.Unauthorized)
                    request.method == HttpMethod.Delete &&
                        (path.endsWith("/auth/sessions/current") || path.endsWith("/users/me")) -> {
                        completedRequests.incrementAndGet()
                        respond("", HttpStatusCode.NoContent)
                    }
                    path.endsWith("/attendance-scores/me") ->
                        respond(
                            """{"generationId":31,"totalScore":92,"attendanceCount":1,
                                |"lateCount":1,"absentCount":0,"earlyLeaveCount":1}
                            """.trimMargin(),
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    else -> respond("{}", headers = headersOf(HttpHeaders.ContentType, "application/json"))
                }
            }

        HttpClient(engine) { install(ContentNegotiation) { json() } }.use { fake ->
            val activeClient = AtomicReference<HttpClient?>(fake)
            installAuthResponses(entryPoint.authenticatedClient(), activeClient)
            installAuthResponses(entryPoint.unauthenticatedClient(), activeClient)
            val previousTokens = runBlocking { entryPoint.tokenStore().currentTokens() }
            try {
                runBlocking {
                    entryPoint.tokenStore().updateTokens(Tokens("test-access", "test-refresh"))
                }
                block(entryPoint, completedRequests)
            } finally {
                runBlocking { entryPoint.tokenStore().updateTokens(previousTokens) }
                activeClient.set(null)
            }
        }
    }

    private fun installAuthResponses(
        realClient: HttpClient,
        activeClient: AtomicReference<HttpClient?>,
    ) {
        realClient.plugin(HttpSend).intercept { request ->
            val fake = activeClient.get() ?: return@intercept execute(request)
            fake.request(request).call
        }
    }

    private fun confirmLogout() {
        composeRule.onNodeWithText("로그아웃").performClick()
        composeRule
            .onNode(hasText("로그아웃") and hasAnyAncestor(isDialog()))
            .performClick()
    }
}
