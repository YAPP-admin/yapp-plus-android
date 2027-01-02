package com.yapp.plus.navigation

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.view.View
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.test.espresso.Espresso
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.intercept.Interceptor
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
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.hamcrest.Matcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class AppNavHostTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<NavigationTestActivity>()

    private lateinit var navController: NavHostController
    private lateinit var restorationTester: StateRestorationTester
    private var hasExited = false
    private val pushMainTarget = mutableStateOf<String?>(null)
    private val pushPostId = mutableStateOf<Long?>(null)
    private val pushSessionId = mutableStateOf<Long?>(null)

    private var selectedPhoto: Uri? = null
    private val created = AtomicInteger(0)
    private val uploads = AtomicInteger(0)
    private val flashQueries = AtomicInteger(0)
    private val edited = AtomicInteger(0)
    private val presignRequests = AtomicInteger(0)
    private val detailReadsAfterEdit = AtomicInteger(0)
    private var editScenario = false
    private var replaceEditPhoto = false

    @Before
    fun setUp() {
        restorationTester = StateRestorationTester(composeRule)
        val owner =
            object : ActivityResultRegistryOwner {
                override val activityResultRegistry =
                    object : ActivityResultRegistry() {
                        override fun <I, O> onLaunch(
                            requestCode: Int,
                            contract: ActivityResultContract<I, O>,
                            input: I,
                            options: ActivityOptionsCompat?,
                        ) {
                            val photo = requireNotNull(selectedPhoto)
                            dispatchResult(requestCode, Activity.RESULT_OK, Intent().setData(photo))
                        }
                    }
            }
        restorationTester.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                YappTheme(darkTheme = false, dynamicColor = false) {
                    navController = rememberNavController()
                    AppNavHost(
                        onExit = { hasExited = true },
                        navController = navController,
                        pushMainTarget = pushMainTarget.value,
                        onPushMainOpened = { pushMainTarget.value = null },
                        pushPostId = pushPostId.value,
                        onPushPostOpened = { pushPostId.value = null },
                        pushSessionId = pushSessionId.value,
                        onPushSessionOpened = { pushSessionId.value = null },
                    )
                }
            }
        }
    }

    @Test
    fun startsAtLoginAndPreservesItAcrossRestoration() {
        assertCurrentRoute<AppNavigationDestination.Login>()
        restorationTester.emulateSavedInstanceStateRestore()
        assertCurrentRoute<AppNavigationDestination.Login>()
        composeRule.runOnIdle { assertTrue(navController.previousBackStackEntry == null) }
        Espresso.pressBack()
        composeRule.runOnIdle { assertTrue(hasExited) }
    }

    @Test
    fun repeatedForwardCallbacksDoNotDuplicateDestinations() {
        assertCurrentRoute<AppNavigationDestination.Login>()
        navigateRepeatedly(AppNavigationDestination.SignUp)
        navigateRepeatedly(AppNavigationDestination.AttendanceComplete)

        popAndAssert<AppNavigationDestination.SignUp>()
        popAndAssert<AppNavigationDestination.Login>()
        composeRule.runOnIdle { assertTrue(navController.previousBackStackEntry == null) }
    }

    @Test
    fun repeatedBackCallbacksPopOnlyTheirOwnEntry() {
        navigateRepeatedly(AppNavigationDestination.SignUp)
        navigateRepeatedly(AppNavigationDestination.AttendanceComplete)

        composeRule.runOnIdle {
            val pendingEntry = checkNotNull(navController.currentBackStackEntry)
            repeat(5) { navController.navigateBackFrom(pendingEntry, onExit = {}) }
        }

        assertCurrentRoute<AppNavigationDestination.SignUp>()
    }

    @Test
    fun restoresTheDestinationAndCompleteBackStack() {
        navigateRepeatedly(AppNavigationDestination.SignUp)
        navigateRepeatedly(AppNavigationDestination.AttendanceComplete)

        restorationTester.emulateSavedInstanceStateRestore()

        assertCurrentRoute<AppNavigationDestination.AttendanceComplete>()
        popAndAssert<AppNavigationDestination.SignUp>()
        popAndAssert<AppNavigationDestination.Login>()
    }

    @Test
    fun opensInboxFromHomeAndReturnsToItFromTheNoticeDetail() {
        withServerFixtures {
            openInbox()
            navigateRepeatedly(AppNavigationDestination.NotificationPost(postId = 42))
            assertCurrentRoute<AppNavigationDestination.NotificationPost>()
            composeRule.runOnIdle {
                val route =
                    checkNotNull(navController.currentBackStackEntry)
                        .toRoute<AppNavigationDestination.NotificationPost>()
                assertEquals(42L, route.postId)
            }
            popAndAssert<AppNavigationDestination.Notifications>()
            popAndAssert<AppNavigationDestination.Main>()
        }
    }

    @Test
    fun opensTheMatchingScheduleSessionAndReturnsToTheInbox() {
        withServerFixtures {
            openInbox()
            waitForText("이번 주 세션 알림")
            composeRule.onNodeWithText("이번 주 세션 알림").performClick()
            assertCurrentRoute<AppNavigationDestination.NotificationSchedule>()
            waitForText("테스트 세션 71")
            composeRule.onNodeWithText("테스트 세션 71").assertIsDisplayed()
            popAndAssert<AppNavigationDestination.Notifications>()
            waitForText("이번 주 세션 알림")
        }
    }

    @Test
    fun teamPhotoApprovalOpensHomeFromInbox() {
        withServerFixtures {
            openInbox()
            waitForText("팀 세션 출석이 확인됐어요")
            composeRule.onNodeWithText("팀 세션 출석이 확인됐어요").performClick()
            assertCurrentRoute<AppNavigationDestination.Main>()
        }
    }

    @Test
    fun myShowsTeamAndBothDetailedAttendanceBadges() {
        withServerFixtures {
            enterMain()
            assertCurrentRoute<AppNavigationDestination.Main>()
            composeRule.onNodeWithText("MY").performClick()
            waitForText("29기 Web 4팀")
            composeRule.onNodeWithText("29기 Web 4팀").assertIsDisplayed()
            waitForText("출석 내역")
            composeRule.onNodeWithText("출석 내역").performClick()
            waitForText("1시간 무단 지각")
            composeRule.onNodeWithText("1시간 무단 지각").assertIsDisplayed()
            composeRule.onNodeWithText("3시간 조퇴").assertIsDisplayed()
        }
    }

    private fun enterMain() {
        composeRule.runOnIdle {
            navController.navigate(AppNavigationDestination.Main) {
                popUpTo<AppNavigationDestination.Login> { inclusive = true }
            }
        }
    }

    @Test
    fun mixedListRoutesIdenticalIdsByTypeAndOpensCreation() {
        withServerFixtures {
            enterMain()
            composeRule.onNodeWithText("커뮤니티").performClick()
            composeRule.onNodeWithText("모임").performClick()
            waitForText("오늘 번개")
            composeRule.onNodeWithText("오늘 번개").performClick()
            assertCurrentRoute<AppNavigationDestination.Impromptu>()
            waitForText("서버 상세")
            composeRule.runOnIdle {
                val entry = checkNotNull(navController.currentBackStackEntry)
                assertEquals(1L, entry.toRoute<AppNavigationDestination.Impromptu>().id)
                assertTrue(entry.destination.isAuthenticatedDestination())
            }
            popAndAssert<AppNavigationDestination.Main>()
            waitForText("같은 ID의 소모임")
            composeRule.onNodeWithText("같은 ID의 소모임").performClick()
            assertCurrentRoute<AppNavigationDestination.Gathering>()
            popAndAssert<AppNavigationDestination.Main>()
            val role = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
            composeRule.onNode(hasText("번개") and role).performClick()
            waitForText("만들기")
            composeRule.onNodeWithText("만들기").performClick()
            assertCurrentRoute<AppNavigationDestination.ImpromptuCreate>()
            composeRule.runOnIdle {
                val destination = checkNotNull(navController.currentDestination)
                assertTrue(destination.isAuthenticatedDestination())
            }
            popAndAssert<AppNavigationDestination.Main>()
            waitForText("오늘 번개")
        }
    }

    @Test
    fun creationReturnsToFlashListAndRefreshesWithNewItem() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val values =
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "yapp-test-${UUID.randomUUID()}")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/YappTests")
            }
        val photo = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        try {
            val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
            requireNotNull(resolver.openOutputStream(photo)).use {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            bitmap.recycle()
            selectedPhoto = photo
            withServerFixtures {
                enterMain()
                composeRule.onNodeWithText("커뮤니티").performClick()
                composeRule.onNodeWithText("모임").performClick()
                waitForText("오늘 번개")
                val role = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
                composeRule.onNode(hasText("번개") and role).performClick()
                waitForText("만들기")
                composeRule.onNodeWithText("만들기").performClick()
                assertCurrentRoute<AppNavigationDestination.ImpromptuCreate>()
                composeRule.onNodeWithContentDescription("번개 이름을 입력해 주세요").performTextInput("새 번개")
                composeRule.onNodeWithContentDescription("내용").performTextInput("테스트 본문")
                Espresso.closeSoftKeyboard()
                composeRule.onNodeWithContentDescription("대표 사진 선택").performScrollTo().performClick()
                composeRule.waitUntil(10_000) {
                    composeRule.onAllNodesWithContentDescription("대표 사진 삭제").fetchSemanticsNodes().isNotEmpty()
                }
                val tomorrow = LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(1)
                pickDate("번개 날짜 선택", tomorrow.plusDays(1))
                pickDate("모집 마감 날짜 선택", tomorrow)
                composeRule.onNodeWithContentDescription("모집 마감 시간 선택").performScrollTo().performClick()
                Espresso.onView(isAssignableFrom(TimePicker::class.java)).inRoot(isDialog()).perform(
                    pickerAction(TimePicker::class.java) {
                        it.hour = 12
                        it.minute = 0
                    },
                )
                Espresso.onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
                composeRule.onNodeWithContentDescription("최대 인원을 입력해 주세요").performScrollTo().performTextInput("3")
                Espresso.closeSoftKeyboard()
                val before = flashQueries.get()
                composeRule.onNode(hasText("번개 만들기") and hasClickAction()).assertIsEnabled().performClick()
                waitForText("새 번개")
                assertCurrentRoute<AppNavigationDestination.Main>()
                assertTrue(flashQueries.get() > before)
                assertEquals(1, uploads.get())
                assertEquals(1, created.get())
                composeRule.onNodeWithText("새 번개").assertIsDisplayed()
                waitForText("번개를 만들었어요")
                val snackbar =
                    composeRule.onNode(
                        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
                            hasAnyDescendant(hasText("번개를 만들었어요")),
                        useUnmergedTree = true,
                    )
                val fab = composeRule.onNode(hasText("만들기") and hasClickAction())
                val navigation =
                    composeRule.onNode(
                        SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup) and
                            hasAnyDescendant(hasText("MY")),
                        useUnmergedTree = true,
                    )
                val snackbarBounds = snackbar.getUnclippedBoundsInRoot()
                val fabBounds = fab.getUnclippedBoundsInRoot()
                val navBounds = navigation.getUnclippedBoundsInRoot()
                assertTrue("Snackbar must overlap the FAB", snackbarBounds.top < fabBounds.bottom)
                assertTrue(snackbarBounds.bottom > fabBounds.top)
                assertTrue(snackbarBounds.left < fabBounds.right && snackbarBounds.right > fabBounds.left)
                assertTrue("Snackbar must not overlap the navigation", snackbarBounds.bottom < navBounds.top)
                assertTrue(
                    "Snackbar and FAB must share the bottom inset: $snackbarBounds vs $fabBounds",
                    (snackbarBounds.bottom - fabBounds.bottom) in (-1).dp..1.dp,
                )
                assertTrue(
                    "Snackbar must sit 16dp above the navigation: $snackbarBounds vs $navBounds",
                    (navBounds.top - snackbarBounds.bottom) in 15.dp..18.dp,
                )
                val file = File(context.getExternalFilesDir(null), "impromptu-created-list-overlap.png")
                val screenshot = composeRule.onRoot().captureToImage().asAndroidBitmap()
                file.outputStream().use { assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                composeRule.onNodeWithText("확인").performClick()
                composeRule.waitUntil(5_000) {
                    composeRule.onAllNodesWithText("번개를 만들었어요").fetchSemanticsNodes().isEmpty()
                }
                fab.assertIsEnabled().performClick()
                assertCurrentRoute<AppNavigationDestination.ImpromptuCreate>()
                popAndAssert<AppNavigationDestination.Main>()
                assertEquals(1, created.get())
            }
        } finally {
            selectedPhoto = null
            resolver.delete(photo, null, null)
        }
    }

    @Test
    fun hostEditsExistingImpromptuKeepingPhotoWithoutUpload() = verifyEditFlow(replacePhoto = false)

    @Test
    fun hostEditsExistingImpromptuUsingNewPhotoAndReturnsToRefreshedDetail() = verifyEditFlow(replacePhoto = true)

    @OptIn(DelicateCoilApi::class)
    private fun verifyEditFlow(replacePhoto: Boolean) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val values =
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "yapp-edit-${UUID.randomUUID()}")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/YappTests")
            }
        val photo = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        val previousImageLoader = SingletonImageLoader.get(context)
        val imageLoader =
            ImageLoader
                .Builder(context)
                .components {
                    add(
                        Interceptor { chain ->
                            if (chain.request.data == "https://photo.invalid/edit-cover.png" ||
                                chain.request.data == "https://photo.invalid/edit-cover-replaced.png"
                            ) {
                                chain
                                    .withRequest(
                                        chain.request
                                            .newBuilder()
                                            .data(photo)
                                            .build(),
                                    ).proceed()
                            } else {
                                chain.proceed()
                            }
                        },
                    )
                }.build()
        try {
            SingletonImageLoader.setUnsafe(imageLoader)
            val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF8B9FAA.toInt()) }
            requireNotNull(resolver.openOutputStream(photo)).use {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            bitmap.recycle()
            selectedPhoto = photo
            editScenario = true
            replaceEditPhoto = replacePhoto
            withServerFixtures {
                enterMain()
                composeRule.onNodeWithText("커뮤니티").performClick()
                composeRule.onNodeWithText("모임").performClick()
                waitForText("오늘 번개")
                composeRule.onNodeWithText("오늘 번개").performClick()
                waitForText("서버 상세")
                composeRule.waitUntil(10_000) {
                    composeRule.onAllNodesWithContentDescription("번개 관리").fetchSemanticsNodes().isNotEmpty()
                }
                composeRule.onNodeWithContentDescription("번개 관리").performClick()
                composeRule.onNodeWithText("수정").performClick()
                assertCurrentRoute<AppNavigationDestination.ImpromptuEdit>()
                waitForText("새 사진을 선택하지 않으면 기존 사진이 유지돼요.")
                val submit = composeRule.onNode(hasText("수정 완료") and hasClickAction())
                submit.assertIsEnabled()
                composeRule.onNodeWithContentDescription("번개 이름을 입력해 주세요").performTextReplacement("수정된 번개")
                Espresso.closeSoftKeyboard()
                assertEquals(0, uploads.get())
                assertEquals(0, presignRequests.get())
                composeRule.onNodeWithContentDescription("번개 대표 사진").assertIsDisplayed()
                if (replacePhoto) {
                    composeRule.onNodeWithContentDescription("대표 사진 선택").performScrollTo().performClick()
                    composeRule.waitUntil(10_000) {
                        composeRule.onAllNodesWithContentDescription("대표 사진 삭제").fetchSemanticsNodes().isNotEmpty()
                    }
                }
                val proof = if (replacePhoto) "replace" else "keep"
                captureEditProof("impromptu-edit-$proof-form.png")
                submit.assertIsEnabled().performClick()
                waitForText("번개를 수정했어요")
                assertCurrentRoute<AppNavigationDestination.Impromptu>()
                waitForText("수정된 번개")
                assertEquals(1, edited.get())
                assertEquals(if (replacePhoto) 1 else 0, uploads.get())
                assertEquals(if (replacePhoto) 1 else 0, presignRequests.get())
                assertEquals(0, created.get())
                assertTrue(detailReadsAfterEdit.get() > 0)
                composeRule.onNodeWithContentDescription("번개 대표 사진").assertIsDisplayed()
                assertEquals(0, composeRule.onAllNodesWithText("사진을 불러오지 못했어요").fetchSemanticsNodes().size)
                captureEditProof("impromptu-edited-$proof-detail.png")
            }
        } finally {
            SingletonImageLoader.setUnsafe(previousImageLoader)
            imageLoader.shutdown()
            selectedPhoto = null
            resolver.delete(photo, null, null)
        }
    }

    private fun captureEditProof(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.getExternalFilesDir(null), name)
        val screenshot = composeRule.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { assertTrue(screenshot.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    private fun pickDate(
        description: String,
        date: LocalDate,
    ) {
        composeRule.onNodeWithContentDescription(description).performScrollTo().performClick()
        Espresso.onView(isAssignableFrom(DatePicker::class.java)).inRoot(isDialog()).perform(
            pickerAction(DatePicker::class.java) { it.updateDate(date.year, date.monthValue - 1, date.dayOfMonth) },
        )
        Espresso.onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
    }

    private fun <T : View> pickerAction(
        type: Class<T>,
        change: (T) -> Unit,
    ): ViewAction =
        object : ViewAction {
            override fun getConstraints(): Matcher<View> = isAssignableFrom(type)

            override fun getDescription(): String = "Set verified native picker date/time"

            override fun perform(
                uiController: UiController,
                view: View,
            ) {
                change(requireNotNull(type.cast(view)))
                uiController.loopMainThreadUntilIdle()
            }
        }

    private fun openInbox() {
        enterMain()
        assertCurrentRoute<AppNavigationDestination.Main>()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescription("알림").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("알림").performClick()
        assertCurrentRoute<AppNavigationDestination.Notifications>()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(10_000) { composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun withServerFixtures(block: () -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entryPoint = EntryPointAccessors.fromApplication(context, AuthE2ETestEntryPoint::class.java)
        val engine =
            MockEngine { request ->
                val path = request.url.encodedPath.removePrefix("/api/")
                val body =
                    when (path) {
                        "sessions/current-week" ->
                            """{"weekStartDate":"2026-11-22","weekEndDate":"2026-11-28","session":null}"""
                        "posts" -> """{"totalPostCount":0,"items":[],"nextCursor":null}"""
                        "gatherings" -> {
                            if (request.url.parameters["filter"] == "IMPROMPTU") flashQueries.incrementAndGet()
                            mixedGatheringsFixture(request.url.parameters["filter"])
                        }
                        "impromptus/thumbnail-images/presign" -> {
                            presignRequests.incrementAndGet()
                            """{"reference":"photo-test","uploadUrl":"https://upload.invalid/photo",
                                "uploadHeaders":{},"uploadExpiresAt":"${Instant.now().plusSeconds(3600)}",
                                "reservationExpiresAt":"${Instant.now().plusSeconds(3600)}"}"""
                        }
                        "/photo" -> {
                            check(request.url.host == "upload.invalid" && request.method == HttpMethod.Put)
                            uploads.incrementAndGet()
                            "{}"
                        }
                        "impromptus" -> {
                            check(request.method == HttpMethod.Post)
                            created.incrementAndGet()
                            """{"id":2}"""
                        }
                        "impromptus/1" -> {
                            if (request.method == HttpMethod.Put) {
                                check(editScenario)
                                val json =
                                    Json
                                        .parseToJsonElement(
                                            (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString(),
                                        ).jsonObject
                                assertEquals("수정된 번개", json["title"]?.jsonPrimitive?.content)
                                if (replaceEditPhoto) {
                                    assertEquals("photo-test", json["thumbnailReference"]?.jsonPrimitive?.content)
                                } else {
                                    assertFalse(json.containsKey("thumbnailReference"))
                                }
                                edited.incrementAndGet()
                                "{}"
                            } else {
                                if (edited.get() > 0) detailReadsAfterEdit.incrementAndGet()
                                val title = if (edited.get() > 0) "수정된 번개" else "오늘 번개"
                                val deadline =
                                    Instant
                                        .now()
                                        .plusSeconds(
                                            3600,
                                        ).truncatedTo(java.time.temporal.ChronoUnit.MINUTES)
                                val thumbnail =
                                    when {
                                        !editScenario -> "null"
                                        edited.get() > 0 && replaceEditPhoto ->
                                            "\"https://photo.invalid/edit-cover-replaced.png\""
                                        else -> "\"https://photo.invalid/edit-cover.png\""
                                    }
                                val participantCount = if (editScenario) 1 else 31
                                """{"id":1,"title":"$title","body":"서버 상세",
                                "thumbnailUrl":$thumbnail,"recruitmentStatus":"RECRUITING","startsDate":"${LocalDate.now().plusDays(
                                    1,
                                )}",
                                "startsTime":null,"participantCount":$participantCount,"capacity":2,
                                "recruitmentDeadlineAt":"$deadline","manuallyClosedAt":null,"openChatUrl":null}"""
                            }
                        }
                        "gatherings/1/participants" ->
                            """{"id":1,"title":"같은 ID의 소모임","subtitle":"소개",
                            "thumbnailReference":"","participantCount":4,"capacity":10,"participants":[]}"""
                        "impromptus/1/participants" -> {
                            val person =
                                if (editScenario) {
                                    """{"name":"방장","position":null,"teamName":null,"isHost":true,"isMe":true}"""
                                } else {
                                    ""
                                }
                            val count = if (editScenario) 1 else 31
                            """{"participantCount":$count,"capacity":2,"participants":[$person]}"""
                        }
                        "users/me/notifications" ->
                            """
                            {"items":[{"id":7,"content":"이번 주 세션 알림","sentDate":"2026-11-25",
                             "type":"SESSION_REMINDER","sessionId":71,"postId":null,
                             "navigationTarget":"SESSION_SCHEDULE"},
                             {"id":8,"content":"팀 세션 출석이 확인됐어요","sentDate":"2026-12-07",
                             "type":"GENERAL","sessionId":71,"postId":null,
                             "navigationTarget":"HOME"}],"nextCursor":null}
                            """.trimIndent()
                        "generations/current/sessions" -> scheduleFixture()
                        "users/me" ->
                            """
                            {"userId":1,"name":"김야뿌","membershipStatus":"PLAYER","generationId":31,
                             "generationNumber":29,"position":"DESIGN",
                             "team":{"teamId":4,"teamName":"Web 4팀"}}
                            """.trimIndent()
                        "attendance-scores/me" ->
                            """
                            {"generationId":31,"totalScore":92,"attendanceCount":1,
                             "lateCount":1,"absentCount":0,"earlyLeaveCount":1}
                            """.trimIndent()
                        "attendance-history" ->
                            """
                            {"summary":{"totalSessionCount":1,"startedSessionCount":1},
                             "items":[{"sessionId":71,"sessionName":"정규 세션",
                             "staffDecisionStatus":null,
                             "attendanceDetails":["UNEXCUSED_LATE_ONE_HOUR",
                                                  "EARLY_LEAVE_THREE_HOUR"]}],
                             "nextCursor":null}
                            """.trimIndent()
                        else -> "{}"
                    }
                respond(
                    body,
                    status =
                        when {
                            path == "impromptus" -> HttpStatusCode.Created
                            path == "impromptus/1" && request.method == HttpMethod.Put -> HttpStatusCode.NoContent
                            else -> HttpStatusCode.OK
                        },
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } }.use { fake ->
            val active = AtomicReference<HttpClient?>(fake)
            entryPoint.authenticatedClient().plugin(HttpSend).intercept { request ->
                val client = active.get() ?: return@intercept execute(request)
                client.request(request).call
            }
            if (selectedPhoto != null) {
                entryPoint.photoUploadClient().plugin(HttpSend).intercept { request ->
                    val client = active.get()
                    if (request.url.host != "upload.invalid" || client == null) return@intercept execute(request)
                    client.request(request).call
                }
            }
            try {
                block()
            } finally {
                active.set(null)
            }
        }
    }

    private fun scheduleFixture(): String {
        val sessions =
            (48..71).joinToString { id ->
                val date = LocalDate.of(2026, 1, 3).plusWeeks((id - 48).toLong())
                """
                {"sessionId":$id,"name":"테스트 세션 $id","date":"$date","dayOfWeek":"SATURDAY",
                 "startTime":"14:00","endTime":"18:00","type":"TEAM","location":null}
                """.trimIndent()
            }
        return """{"generationId":31,"generationNumber":31,"sessions":[$sessions]}"""
    }

    private fun mixedGatheringsFixture(filter: String?): String {
        val flash = """{"type":"IMPROMPTU","id":1,"title":"오늘 번개","body":"서버가 반환한 오늘 목록",
           "thumbnailUrl":null,"recruitmentStatus":"RECRUITING","startsDate":"${LocalDate.now()}",
           "startsTime":null,"participantCount":31,"capacity":2}"""
        val gathering = """{"type":"GATHERING","id":1,"title":"같은 ID의 소모임","subtitle":"소개",
           "thumbnailReference":"","recruitmentStatus":"CLOSED",
           "recruitmentClosesAt":"2026-12-20T00:00:00Z","participantCount":4,"capacity":null,
           "status":"ACTIVE","startDate":"2026-12-01","endDate":"2027-01-31","openChatUrl":null}"""
        val fresh = """{"type":"IMPROMPTU","id":2,"title":"새 번개","body":"테스트 본문",
            "thumbnailUrl":null,"recruitmentStatus":"RECRUITING","startsDate":"${LocalDate.now().plusDays(2)}",
            "startsTime":null,"participantCount":1,"capacity":3}"""
        val items =
            buildList {
                if (filter != "GATHERING") {
                    if (created.get() > 0) add(fresh)
                    add(flash)
                }
                if (filter != "IMPROMPTU") add(gathering)
            }.joinToString(",")
        return """{"items":[$items],"nextCursor":null}"""
    }

    @Test
    fun homePushKeepsTheExistingMainEntryAndItsConfirmationState() {
        enterMain()
        assertCurrentRoute<AppNavigationDestination.Main>()
        val original = AtomicReference<androidx.navigation.NavBackStackEntry>()
        composeRule.runOnIdle {
            original.set(navController.currentBackStackEntry)
            original.get().savedStateHandle["confirmationMarker"] = 42L
            navController.navigate(AppNavigationDestination.Notifications)
        }
        assertCurrentRoute<AppNavigationDestination.Notifications>()
        composeRule.runOnIdle { pushMainTarget.value = "HOME" }
        assertCurrentRoute<AppNavigationDestination.Main>()
        composeRule.runOnIdle {
            assertTrue(original.get() === navController.currentBackStackEntry)
            assertEquals(42L, original.get().savedStateHandle.get<Long>("confirmationMarker"))
            assertEquals(null, pushMainTarget.value)
        }
    }

    @Test
    fun waitsForLoginBeforeOpeningThePushNotice() {
        composeRule.runOnIdle {
            pushPostId.value = 42
        }
        assertCurrentRoute<AppNavigationDestination.Login>()

        enterMain()

        assertCurrentRoute<AppNavigationDestination.NotificationPost>()
        composeRule.runOnIdle {
            val route =
                checkNotNull(navController.currentBackStackEntry)
                    .toRoute<AppNavigationDestination.NotificationPost>()
            assertEquals(42L, route.postId)
            assertEquals(null, pushPostId.value)
        }
        popAndAssert<AppNavigationDestination.Main>()
    }

    @Test
    fun waitsForLoginBeforeOpeningThePushSchedule() {
        composeRule.runOnIdle {
            pushSessionId.value = 71
        }
        assertCurrentRoute<AppNavigationDestination.Login>()

        enterMain()

        assertCurrentRoute<AppNavigationDestination.NotificationSchedule>()
        composeRule.runOnIdle {
            val route =
                checkNotNull(navController.currentBackStackEntry)
                    .toRoute<AppNavigationDestination.NotificationSchedule>()
            assertEquals(71L, route.sessionId)
            assertEquals(null, pushSessionId.value)
        }
        popAndAssert<AppNavigationDestination.Main>()
    }

    @Test
    fun signupDoesNotCompleteWithoutServerAuthentication() {
        navigateRepeatedly(AppNavigationDestination.SignUp)
        composeRule.onNodeWithText("다음").assertIsNotEnabled()
        updateInput("이름")
        composeRule.onNodeWithText("다음").assertIsEnabled().performClick()
        updateInput("01012345678", actionText = "회원가입")
        composeRule.onNodeWithText("회원가입").assertIsNotEnabled()
        composeRule.onNodeWithText("회원가입을 완료했어요!").assertDoesNotExist()
        assertCurrentRoute<AppNavigationDestination.SignUp>()
    }

    @Test
    fun preservesInputsAcrossRestorationAndNavigationBack() {
        navigateRepeatedly(AppNavigationDestination.SignUp)
        updateInput("이름")
        composeRule.onNodeWithText("다음").performClick()
        updateInput("01012345678", actionText = "회원가입")

        restorationTester.emulateSavedInstanceStateRestore()

        assertCurrentRoute<AppNavigationDestination.SignUp>()
        composeRule.onNode(hasSetTextAction()).assertTextContains("010-1234-5678")
        composeRule.onNodeWithContentDescription("뒤로 가기").performClick()
        composeRule.onNode(hasSetTextAction()).assertTextContains("이름")
        composeRule.onNodeWithContentDescription("뒤로 가기").performClick()
        composeRule.onNodeWithText("구글로 계속하기").assertIsDisplayed()
        navigateRepeatedly(AppNavigationDestination.SignUp)
        composeRule.onNode(hasSetTextAction()).assertTextContains("이름")
    }

    private fun updateInput(
        value: String,
        actionText: String = "다음",
    ) {
        val input = composeRule.onNode(hasSetTextAction())
        input.performTextInput(value)
        input.performImeAction()
        Espresso.closeSoftKeyboard()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size == 1 &&
                composeRule.onAllNodesWithText(actionText).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun navigateRepeatedly(destination: AppNavigationDestination) {
        composeRule.runOnIdle {
            val entry = checkNotNull(navController.currentBackStackEntry)
            repeat(5) { navController.navigateFrom(entry, destination) }
        }
        composeRule.waitForIdle()
    }

    private inline fun <reified T : AppNavigationDestination> popAndAssert() {
        composeRule.runOnIdle { assertTrue(navController.popBackStack()) }
        assertCurrentRoute<T>()
    }

    private inline fun <reified T : AppNavigationDestination> assertCurrentRoute() {
        composeRule.runOnIdle {
            assertTrue(navController.currentDestination?.hasRoute<T>() == true)
        }
    }
}
