package com.yapp.plus.navigation

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.di.AuthE2ETestEntryPoint
import com.yapp.plus.feature.splash.SplashScreen
import com.yapp.plus.testing.NavigationTestActivity
import dagger.hilt.android.EntryPointAccessors
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.request.request
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class RequiredUpdateUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<NavigationTestActivity>()

    @Test
    fun requiredUpdateCannotBeDismissedAndStoreReturnKeepsEntryBlocked() {
        withPolicyFixture {
            var enteredApp = false
            var storeRequests = 0
            composeRule.setContent {
                YappTheme(darkTheme = false, dynamicColor = false) {
                    SplashScreen(
                        onOpenMain = { enteredApp = true },
                        onOpenLogin = { enteredApp = true },
                        onUpdate = { storeRequests++ },
                    )
                }
            }
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("업데이트가 필요해요").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("더 안정적인 서비스를 위해 최신 버전으로 업데이트해 주세요.").assertIsDisplayed()
            Espresso.pressBack()
            composeRule.onNodeWithText("업데이트가 필요해요").assertIsDisplayed()
            composeRule.onNodeWithText("업데이트하기").performClick()
            composeRule.onNodeWithText("업데이트가 필요해요").assertIsDisplayed()
            composeRule.runOnIdle {
                assertFalse(enteredApp)
                assertEquals(1, storeRequests)
            }
        }
    }

    @Test
    fun opensProductionListingWithBrowserFallback() {
        val requests = mutableListOf<Intent>()
        val context =
            object : ContextWrapper(composeRule.activity) {
                override fun startActivity(intent: Intent) {
                    requests.add(intent)
                    if (intent.data?.scheme == "market") throw ActivityNotFoundException()
                }
            }
        context.openYappStore()
        assertEquals(listOf("market", "https"), requests.map { it.data?.scheme })
        assertEquals(PLAY_STORE_URL, requests.last().dataString)
        assertEquals("com.yapp.plus", requests.first().data?.getQueryParameter("id"))
    }

    @Test
    fun missingStoreAndBrowserLeaveUpdateGateAvailable() {
        var attempts = 0
        val context =
            object : ContextWrapper(composeRule.activity) {
                override fun startActivity(intent: Intent) {
                    attempts++
                    throw ActivityNotFoundException()
                }
            }
        context.openYappStore()
        assertEquals(2, attempts)
    }

    private fun withPolicyFixture(block: () -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entryPoint = EntryPointAccessors.fromApplication(context, AuthE2ETestEntryPoint::class.java)
        val engine =
            MockEngine { request ->
                assertEquals("/api/app-versions/minimum", request.url.encodedPath)
                assertEquals("android", request.url.parameters["platform"])
                assertNull(request.headers[HttpHeaders.Authorization])
                respond(
                    """{"platform":"android","minimumBuildVersion":9223372036854775807}""",
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } }.use { fake ->
            val active = AtomicReference<HttpClient?>(fake)
            entryPoint.unauthenticatedClient().plugin(HttpSend).intercept { request ->
                val client = active.get() ?: return@intercept execute(request)
                client.request(request).call
            }
            try {
                block()
            } finally {
                active.set(null)
            }
        }
    }
}
