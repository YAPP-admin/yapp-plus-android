package com.yapp.plus.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.yapp.plus.BuildConfig
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.toast.YappToastManager
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.gathering.model.GatheringType
import com.yapp.plus.domain.notification.model.SettlementNotificationTarget
import com.yapp.plus.feature.board.BoardRoute
import com.yapp.plus.feature.community.afterparty.AfterpartyRoute
import com.yapp.plus.feature.community.gathering.GatheringDetailRoute
import com.yapp.plus.feature.community.gathering.GatheringPostRoute
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateRoute
import com.yapp.plus.feature.community.impromptu.ImpromptuDetailRoute
import com.yapp.plus.feature.community.mysettlement.MySettlementsRoute
import com.yapp.plus.feature.community.settlement.SettlementEditorRoute
import com.yapp.plus.feature.community.settlement.SettlementRoute
import com.yapp.plus.feature.home.attendance.HomeAttendanceCompleteScreen
import com.yapp.plus.feature.home.notification.HomeNotificationsRoute
import com.yapp.plus.feature.home.team.verificationfeed.TeamVerificationFeedRoute
import com.yapp.plus.feature.home.team.verifications.TeamVerificationListRoute
import com.yapp.plus.feature.login.LoginRoute
import com.yapp.plus.feature.signup.SignUpRoute
import com.yapp.plus.notification.PUSH_TARGET_HOME
import com.yapp.plus.notification.PUSH_TARGET_NOTIFICATION_LIST
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val NOTIFICATION_HOME_REQUEST_KEY = "notificationHomeRequest"

private const val SETTLEMENT_CREATED_RECIPIENTS = "settlementCreatedRecipients"
private const val IMPROMPTU_CREATED_REQUEST = "impromptuCreatedRequest"
private const val IMPROMPTU_EDITED_REQUEST = "impromptuEditedRequest"

@Composable
internal fun AppNavHost(
    onExit: () -> Unit,
    onGoogleCredentialReceived: suspend (GoogleLoginCredential) -> AuthResult = {
        AuthResult.Failed(com.yapp.plus.domain.auth.model.AuthFailure.Unavailable)
    },
    settingsScreen: (@Composable (onBack: () -> Unit) -> Unit)? = null,
    registrationToken: () -> String? = { null },
    onRegistrationCompleted: () -> Unit = {},
    onReviewRequired: (SessionAccess) -> Unit = {},
    onApprovalGranted: () -> Unit = {},
    memberContentEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    startDestination: AppNavigationDestination = AppNavigationDestination.Login,
    navController: NavHostController = rememberNavController(),
    onHomeEntered: () -> Unit = {},
    pushMainTarget: String? = null,
    onPushMainOpened: () -> Unit = {},
    pushPostId: Long? = null,
    onPushPostOpened: () -> Unit = {},
    pushSessionId: Long? = null,
    onPushSessionOpened: () -> Unit = {},
    pushSettlement: SettlementNotificationTarget? = null,
    onPushSettlementOpened: () -> Unit = {},
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(pushMainTarget, currentEntry) {
        val entry = currentEntry ?: return@LaunchedEffect
        if (!memberContentEnabled || !entry.destination.isAuthenticatedDestination()) return@LaunchedEffect
        when (pushMainTarget) {
            PUSH_TARGET_HOME -> navController.openNotificationHome()
            PUSH_TARGET_NOTIFICATION_LIST ->
                navController.navigate(AppNavigationDestination.Notifications) {
                    launchSingleTop = true
                }
            else -> return@LaunchedEffect
        }
        onPushMainOpened()
    }
    LaunchedEffect(pushPostId, currentEntry) {
        val entry = currentEntry ?: return@LaunchedEffect
        if (pushPostId == null) return@LaunchedEffect
        if (!memberContentEnabled || !entry.destination.isAuthenticatedDestination()) return@LaunchedEffect
        val destination = AppNavigationDestination.NotificationPost(pushPostId)
        val isAlreadyOpen =
            entry.destination.hasRoute<AppNavigationDestination.NotificationPost>() &&
                entry.toRoute<AppNavigationDestination.NotificationPost>() == destination
        if (!isAlreadyOpen) {
            navController.navigate(destination) { launchSingleTop = true }
        }
        onPushPostOpened()
    }
    LaunchedEffect(pushSessionId, currentEntry) {
        val entry = currentEntry ?: return@LaunchedEffect
        if (pushSessionId == null) return@LaunchedEffect
        if (!memberContentEnabled || !entry.destination.isAuthenticatedDestination()) return@LaunchedEffect
        val destination = AppNavigationDestination.NotificationSchedule(pushSessionId)
        val isAlreadyOpen =
            entry.destination.hasRoute<AppNavigationDestination.NotificationSchedule>() &&
                entry.toRoute<AppNavigationDestination.NotificationSchedule>() == destination
        if (!isAlreadyOpen) {
            navController.navigate(destination) { launchSingleTop = true }
        }
        onPushSessionOpened()
    }
    LaunchedEffect(pushSettlement, currentEntry) {
        val entry = currentEntry ?: return@LaunchedEffect
        val target = pushSettlement ?: return@LaunchedEffect
        if (!memberContentEnabled || !entry.destination.isAuthenticatedDestination()) return@LaunchedEffect
        val destination = AppNavigationDestination.Settlement(target.afterpartyId, target.settlementId)
        val alreadyOpen =
            entry.destination.hasRoute<AppNavigationDestination.Settlement>() &&
                entry.toRoute<AppNavigationDestination.Settlement>() == destination
        if (!alreadyOpen) navController.navigate(destination) { launchSingleTop = true }
        onPushSettlementOpened()
    }
    BackHandler(
        enabled = currentEntry != null && navController.previousBackStackEntry == null,
        onBack = onExit,
    )
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize(),
    ) {
        val mainContent: @Composable (NavBackStackEntry, Long?) -> Unit = { entry, sessionId ->
            val homeNavigationRequest by entry.savedStateHandle
                .getStateFlow(NOTIFICATION_HOME_REQUEST_KEY, 0L)
                .collectAsStateWithLifecycle()
            val impromptuCreationRequest by entry.savedStateHandle
                .getStateFlow(IMPROMPTU_CREATED_REQUEST, 0L)
                .collectAsStateWithLifecycle()
            MainTabScaffold(
                impromptuCreationRequest = impromptuCreationRequest,
                homeNavigationRequest = homeNavigationRequest,
                initialTab = if (sessionId == null) MainTab.Home else MainTab.Schedule,
                onHomeEntered = onHomeEntered,
                scheduleSessionId = sessionId,
                onAfterpartyClick = { navController.navigateFrom(entry, AppNavigationDestination.Afterparty(it)) },
                onSettlementsClick = { navController.navigateFrom(entry, AppNavigationDestination.MySettlements) },
                onVerificationsClick = {
                    navController.navigateFrom(entry, AppNavigationDestination.TeamVerifications)
                },
                onGatheringClick = { key ->
                    val destination =
                        when (key.type) {
                            GatheringType.GATHERING -> AppNavigationDestination.Gathering(key.id)
                            GatheringType.IMPROMPTU -> AppNavigationDestination.Impromptu(key.id)
                        }
                    navController.navigateFrom(entry, destination)
                },
                onImpromptuCreate = {
                    navController.navigateFrom(entry, AppNavigationDestination.ImpromptuCreate)
                },
                onNotificationsClick = {
                    navController.navigateFrom(entry, AppNavigationDestination.Notifications)
                },
                onAttendanceComplete = {
                    navController.navigateFrom(entry, AppNavigationDestination.AttendanceComplete)
                },
                settingsScreen = settingsScreen,
            )
        }
        composable<AppNavigationDestination.Login> { entry ->
            val uriHandler = LocalUriHandler.current
            val contactChannelUrl = stringResource(R.string.yapp_contact_channel_url)
            LoginRoute(
                onBack = { navController.navigateBackFrom(entry, onExit) },
                onGoogleCredentialReceived = { credential ->
                    val result = onGoogleCredentialReceived(credential)
                    withContext(Dispatchers.Main.immediate) {
                        when (result) {
                            AuthResult.SignedIn -> {
                                onApprovalGranted()
                                navController.navigateToAuthenticatedMain(entry)
                                true
                            }

                            is AuthResult.ReviewRequired -> {
                                onReviewRequired(result.access)
                                true
                            }

                            is AuthResult.SignupRequired -> {
                                navController.navigateFrom(entry, AppNavigationDestination.SignUp)
                                true
                            }

                            is AuthResult.Failed -> false
                        }
                    }
                },
                onReportError = { runCatching { uriHandler.openUri(contactChannelUrl) } },
            )
        }
        composable<AppNavigationDestination.SignUp> { entry ->
            SignUpRoute(
                onBack = { navController.navigateBackFromSignUp(entry, onExit) },
                registrationToken = registrationToken(),
                onRegistrationCompleted = {
                    onRegistrationCompleted()
                    onApprovalGranted()
                    navController.navigateToAuthenticatedMain(entry)
                },
                onReviewRequired = onReviewRequired,
                modifier = Modifier.fillMaxSize(),
            )
        }
        composable<AppNavigationDestination.Main> { entry ->
            if (memberContentEnabled) mainContent(entry, null)
        }
        composable<AppNavigationDestination.NotificationSchedule> { entry ->
            if (!memberContentEnabled) return@composable
            mainContent(entry, entry.toRoute<AppNavigationDestination.NotificationSchedule>().sessionId)
        }
        composable<AppNavigationDestination.TeamVerifications> { entry ->
            if (!memberContentEnabled) return@composable
            TeamVerificationListRoute(
                onBack = { navController.navigateBackFrom(entry, onExit) },
                onSessionClick = { sessionId, sessionTitle, photoId ->
                    navController.navigateFrom(
                        entry,
                        AppNavigationDestination.TeamVerificationFeed(sessionId, sessionTitle, photoId),
                    )
                },
            )
        }
        composable<AppNavigationDestination.TeamVerificationFeed> { entry ->
            if (!memberContentEnabled) return@composable
            val destination = entry.toRoute<AppNavigationDestination.TeamVerificationFeed>()
            TeamVerificationFeedRoute(
                sessionId = destination.sessionId,
                sessionTitle = destination.sessionTitle,
                photoId = destination.photoId,
                onBack = { navController.navigateBackFrom(entry, onExit) },
            )
        }
        composable<AppNavigationDestination.AttendanceComplete> { entry ->
            if (!memberContentEnabled) return@composable
            HomeAttendanceCompleteScreen(
                onConfirm = { navController.navigateBackFrom(entry, onExit) },
            )
        }
        composable<AppNavigationDestination.Notifications> { entry ->
            if (!memberContentEnabled) return@composable
            HomeNotificationsRoute(
                onBack = { navController.navigateBackFrom(entry, onExit) },
                onSettlementClick = { target ->
                    navController.navigateFrom(
                        entry,
                        AppNavigationDestination.Settlement(target.afterpartyId, target.settlementId),
                    )
                },
                onPostClick = {
                    navController.navigateFrom(entry, AppNavigationDestination.NotificationPost(it))
                },
                onHomeClick = { navController.openNotificationHome() },
                onSessionClick = {
                    navController.navigateFrom(entry, AppNavigationDestination.NotificationSchedule(it))
                },
            )
        }
        if (BuildConfig.DEBUG) {
            composable<AppNavigationDestination.Impromptu> { entry ->
                if (!memberContentEnabled) return@composable
                val editRequest by entry.savedStateHandle
                    .getStateFlow(IMPROMPTU_EDITED_REQUEST, 0L)
                    .collectAsStateWithLifecycle()
                val id = entry.toRoute<AppNavigationDestination.Impromptu>().id
                ImpromptuDetailRoute(
                    onBack = { navController.navigateBackFrom(entry, onExit) },
                    onEdit = { navController.navigateFrom(entry, AppNavigationDestination.ImpromptuEdit(id)) },
                    editRequest = editRequest,
                )
            }
            composable<AppNavigationDestination.ImpromptuCreate> { entry ->
                if (!memberContentEnabled) return@composable
                ImpromptuCreateRoute(
                    onBack = { navController.navigateBackFrom(entry, onExit) },
                    onCreated = {
                        if (navController.currentBackStackEntry == entry &&
                            entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                        ) {
                            navController.previousBackStackEntry?.savedStateHandle?.let {
                                it[IMPROMPTU_CREATED_REQUEST] =
                                    (it.get<Long>(IMPROMPTU_CREATED_REQUEST) ?: 0L) + 1L
                            }
                            navController.navigateBackFrom(entry, onExit)
                        }
                    },
                )
            }
            composable<AppNavigationDestination.ImpromptuEdit> { entry ->
                if (!memberContentEnabled) return@composable
                ImpromptuCreateRoute(
                    onBack = { navController.navigateBackFrom(entry, onExit) },
                    onCreated = {
                        if (navController.currentBackStackEntry == entry &&
                            entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                        ) {
                            navController.previousBackStackEntry?.savedStateHandle?.let {
                                it[IMPROMPTU_EDITED_REQUEST] = (it.get<Long>(IMPROMPTU_EDITED_REQUEST) ?: 0L) + 1L
                            }
                            navController.navigateBackFrom(entry, onExit)
                        }
                    },
                )
            }
            composable<AppNavigationDestination.Gathering> { entry ->
                if (!memberContentEnabled) return@composable
                val target = entry.toRoute<AppNavigationDestination.Gathering>()
                GatheringDetailRoute(
                    onBack = { navController.navigateBackFrom(entry, onExit) },
                    onPost = {
                        navController.navigateFrom(
                            entry,
                            AppNavigationDestination.GatheringPost(target.id, it),
                        )
                    },
                )
            }
            composable<AppNavigationDestination.GatheringPost> { entry ->
                if (!memberContentEnabled) return@composable
                GatheringPostRoute(
                    onBack = { navController.navigateBackFrom(entry, onExit) },
                    onDeleted = { navController.navigateBackFrom(entry, onExit) },
                )
            }
        }
        composable<AppNavigationDestination.Afterparty> { entry ->
            if (!memberContentEnabled) return@composable
            val id = entry.toRoute<AppNavigationDestination.Afterparty>().id
            val recipientCount by entry.savedStateHandle
                .getStateFlow<Int?>(SETTLEMENT_CREATED_RECIPIENTS, null)
                .collectAsStateWithLifecycle()
            AfterpartyRoute(
                id = id,
                settlementRecipientCount = recipientCount,
                onSettlementResultConsumed = {
                    entry.savedStateHandle[SETTLEMENT_CREATED_RECIPIENTS] = null
                },
                onBack = { navController.navigateBackFrom(entry, onExit) },
                onSettlementClick = { navController.navigateFrom(entry, AppNavigationDestination.Settlement(id, it)) },
                onAddSettlement = { navController.navigateFrom(entry, AppNavigationDestination.SettlementEditor(id)) },
            )
        }
        composable<AppNavigationDestination.Settlement> { entry ->
            if (!memberContentEnabled) return@composable
            val target = entry.toRoute<AppNavigationDestination.Settlement>()
            SettlementRoute(
                afterpartyId = target.afterpartyId,
                settlementId = target.settlementId,
                onBack = { navController.navigateBackFrom(entry, onExit) },
                onEdit = {
                    navController.navigateFrom(
                        entry,
                        AppNavigationDestination.SettlementEditor(target.afterpartyId, target.settlementId),
                    )
                },
            )
        }
        composable<AppNavigationDestination.SettlementEditor> { entry ->
            if (!memberContentEnabled) return@composable
            val target = entry.toRoute<AppNavigationDestination.SettlementEditor>()
            val onBack = { navController.navigateBackFrom(entry, onExit) }
            var isSaving by remember { mutableStateOf(false) }
            BackHandler(enabled = isSaving) {}
            SettlementEditorRoute(
                afterpartyId = target.afterpartyId,
                settlementId = target.settlementId,
                onBack = onBack,
                onSaved = { count: Int? ->
                    if (count != null) {
                        navController.previousBackStackEntry
                            ?.takeIf { it.destination.hasRoute<AppNavigationDestination.Afterparty>() }
                            ?.savedStateHandle
                            ?.set(SETTLEMENT_CREATED_RECIPIENTS, count)
                    }
                    onBack()
                },
                onSavingChanged = { isSaving = it },
            )
        }
        composable<AppNavigationDestination.MySettlements> { entry ->
            if (!memberContentEnabled) return@composable
            MySettlementsRoute(
                onBack = { navController.navigateBackFrom(entry, onExit) },
                onClick = { afterpartyId, settlementId ->
                    navController.navigateFrom(entry, AppNavigationDestination.Settlement(afterpartyId, settlementId))
                },
            )
        }
        composable<AppNavigationDestination.NotificationPost> { entry ->
            if (!memberContentEnabled) return@composable
            BoardRoute(
                toastManager = remember { YappToastManager() },
                noticeId = entry.toRoute<AppNavigationDestination.NotificationPost>().postId,
                onNoticeClick = {},
                onBack = { navController.navigateBackFrom(entry, onExit) },
            )
        }
    }
}

internal fun NavDestination.isAuthenticatedDestination(): Boolean =
    hasRoute<AppNavigationDestination.Main>() ||
        hasRoute<AppNavigationDestination.AttendanceComplete>() ||
        hasRoute<AppNavigationDestination.TeamVerifications>() ||
        hasRoute<AppNavigationDestination.TeamVerificationFeed>() ||
        hasRoute<AppNavigationDestination.Notifications>() ||
        hasRoute<AppNavigationDestination.NotificationPost>() ||
        hasRoute<AppNavigationDestination.NotificationSchedule>() ||
        hasRoute<AppNavigationDestination.Gathering>() ||
        hasRoute<AppNavigationDestination.GatheringPost>() ||
        hasRoute<AppNavigationDestination.Impromptu>() ||
        hasRoute<AppNavigationDestination.ImpromptuCreate>() ||
        hasRoute<AppNavigationDestination.ImpromptuEdit>() ||
        hasRoute<AppNavigationDestination.Afterparty>() ||
        hasRoute<AppNavigationDestination.Settlement>() ||
        hasRoute<AppNavigationDestination.SettlementEditor>() ||
        hasRoute<AppNavigationDestination.MySettlements>()

private fun NavHostController.navigateToAuthenticatedMain(entry: NavBackStackEntry) {
    if (currentBackStackEntry != entry) return
    navigate(AppNavigationDestination.Main) {
        popUpTo<AppNavigationDestination.Login> { inclusive = true }
        launchSingleTop = true
    }
}

internal fun NavHostController.navigateFrom(
    entry: NavBackStackEntry,
    destination: AppNavigationDestination,
) {
    if (!canNavigateFrom(entry)) return
    navigate(destination) {
        launchSingleTop = true
        restoreState = destination == AppNavigationDestination.SignUp
    }
}

internal fun NavHostController.navigateBackFromSignUp(
    entry: NavBackStackEntry,
    onExit: () -> Unit,
) {
    if (!canNavigateFrom(entry)) return
    if (previousBackStackEntry == null) {
        onExit()
    } else {
        popBackStack<AppNavigationDestination.SignUp>(inclusive = true, saveState = true)
    }
}

internal fun NavHostController.navigateBackFrom(
    entry: NavBackStackEntry,
    onExit: () -> Unit,
) {
    if (!canNavigateFrom(entry)) return
    if (previousBackStackEntry == null) {
        onExit()
    } else {
        popBackStack()
    }
}

private fun NavHostController.canNavigateFrom(entry: NavBackStackEntry): Boolean =
    currentBackStackEntry == entry && entry.lifecycle.currentState == Lifecycle.State.RESUMED

private fun NavHostController.openNotificationHome() {
    val mainEntry = runCatching { getBackStackEntry<AppNavigationDestination.Main>() }.getOrNull()
    if (mainEntry != null) {
        val handle = mainEntry.savedStateHandle
        handle[NOTIFICATION_HOME_REQUEST_KEY] = (handle.get<Long>(NOTIFICATION_HOME_REQUEST_KEY) ?: 0) + 1
        if (currentBackStackEntry != mainEntry) {
            popBackStack<AppNavigationDestination.Main>(inclusive = false)
        }
        return
    }
    navigate(AppNavigationDestination.Main) { launchSingleTop = true }
}
