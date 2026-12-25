package com.yapp.plus.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.notification.model.SettlementNotificationTarget
import com.yapp.plus.feature.setting.SettingsRoute
import com.yapp.plus.feature.signup.ReviewAccessContent
import com.yapp.plus.feature.splash.SplashScreen
import com.yapp.plus.notification.NotificationSettingsRoute
import kotlinx.coroutines.flow.first

@Composable
internal fun AppNavigationRoute(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    onSessionReady: () -> Unit = {},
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
    val authViewModel: AppAuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    var splashDestination by remember {
        // An Activity recreation retains this ViewModel, including logout and review state.
        // A new process starts with null and must run the server-backed splash check.
        mutableStateOf<AppNavigationDestination?>(
            when (authViewModel.uiState.value.access) {
                SessionAccess.Approved -> AppNavigationDestination.Main
                null -> null
                else -> AppNavigationDestination.Login
            },
        )
    }
    val startDestination = splashDestination
    if (startDestination == null) {
        val context = LocalContext.current
        SplashScreen(
            onOpenMain = {
                authViewModel.onSessionAccessChanged(SessionAccess.Approved)
                splashDestination = AppNavigationDestination.Main
            },
            onOpenLogin = {
                authViewModel.onSessionAccessChanged(SessionAccess.SignedOut)
                splashDestination = AppNavigationDestination.Login
            },
            onOpenReview = {
                authViewModel.onReviewRequired(it)
                splashDestination = AppNavigationDestination.Login
            },
            onUpdate = context::openYappStore,
            modifier = modifier,
        )
        return
    }

    val access = authState.access
    if (access?.requiresReview == true) {
        ReviewAccessContent(
            access = access,
            onCheckAgain = {
                splashDestination = AppNavigationDestination.Login
                authViewModel.onCheckAgain()
            },
            onLogout = { authViewModel.onReviewOperation(withdraw = false) },
            onWithdraw = { authViewModel.onReviewOperation(withdraw = true) },
            onExit = onExit,
            isBusy = authState.isReviewBusy,
            hasOperationFailed = authState.hasReviewOperationFailed,
            onErrorDismissed = authViewModel::onReviewErrorDismissed,
            modifier = modifier.safeDrawingPadding(),
        )
        // The authenticated navigation graph is not composed while approval is uncertain.
        LaunchedEffect(Unit) { splashDestination = AppNavigationDestination.Login }
        return
    }

    val navController = rememberNavController()
    val refreshRejected by authViewModel.refreshRejected.collectAsStateWithLifecycle(false)
    val approvalRequired by authViewModel.approvalRequired.collectAsStateWithLifecycle(false)
    val currentEntry by navController.currentBackStackEntryAsState()
    var isNavigationReady by remember { mutableStateOf(false) }
    LaunchedEffect(navController) {
        if (!authViewModel.uiState.value.hasValidatedRestoredDestination) {
            val restoredDestination = navController.currentBackStackEntryFlow.first().destination
            navController.validateRestoredDestination(restoredDestination, startDestination)
            authViewModel.onRestoredDestinationValidated()
        }
        isNavigationReady = true
    }
    LaunchedEffect(refreshRejected, isNavigationReady) {
        if (refreshRejected && isNavigationReady) {
            authViewModel.onSessionAccessChanged(SessionAccess.SignedOut)
            navController.returnToLogin()
        }
    }

    LaunchedEffect(access, isNavigationReady) {
        if (access == SessionAccess.SignedOut &&
            isNavigationReady &&
            currentEntry?.destination?.isAuthenticatedDestination() == true
        ) {
            navController.returnToLogin()
        }
    }

    LaunchedEffect(approvalRequired, access) {
        if (approvalRequired && access == SessionAccess.Approved) {
            authViewModel.onReviewRequired(SessionAccess.Unavailable)
        }
    }

    val canRenderMemberContent =
        access == SessionAccess.Approved && !refreshRejected && !approvalRequired
    val pushTarget = listOf(pushMainTarget, pushPostId, pushSessionId, pushSettlement)
    var verifiedPushTarget by remember { mutableStateOf<List<Any?>?>(null) }
    val hasPush = pushTarget.any { it != null }
    LaunchedEffect(pushTarget, canRenderMemberContent, isNavigationReady) {
        verifiedPushTarget = null
        if (hasPush && canRenderMemberContent && isNavigationReady) {
            if (authViewModel.checkMemberAccess()) verifiedPushTarget = pushTarget
        }
    }

    val canOpenPush =
        isNavigationReady &&
            canRenderMemberContent &&
            currentEntry?.destination?.isAuthenticatedDestination() == true &&
            (!hasPush || verifiedPushTarget == pushTarget)
    LaunchedEffect(canOpenPush) {
        if (canOpenPush) onSessionReady()
    }

    SettingsRoute(
        onSignedOut = {
            authViewModel.onSessionAccessChanged(SessionAccess.SignedOut)
            navController.returnToLogin()
        },
        notificationSettings = { NotificationSettingsRoute() },
    ) { settingsScreen ->
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = YappMainColor.surface,
        ) { innerPadding ->
            AppNavHost(
                onExit = onExit,
                navController = navController,
                startDestination = startDestination,
                onGoogleCredentialReceived = authViewModel::authenticateWithGoogle,
                registrationToken = { authViewModel.registrationToken },
                onRegistrationCompleted = authViewModel::onRegistrationCompleted,
                onReviewRequired = authViewModel::onReviewRequired,
                onApprovalGranted = { authViewModel.onSessionAccessChanged(SessionAccess.Approved) },
                memberContentEnabled = canRenderMemberContent && isNavigationReady,
                settingsScreen = settingsScreen,
                onHomeEntered = onHomeEntered,
                pushMainTarget = pushMainTarget.takeIf { canOpenPush },
                onPushMainOpened = onPushMainOpened,
                pushPostId = pushPostId.takeIf { canOpenPush },
                onPushPostOpened = onPushPostOpened,
                pushSessionId = pushSessionId.takeIf { canOpenPush },
                onPushSessionOpened = onPushSessionOpened,
                pushSettlement = pushSettlement.takeIf { canOpenPush },
                onPushSettlementOpened = onPushSettlementOpened,
                modifier =
                    Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
            )
        }
    }
}

private fun NavHostController.validateRestoredDestination(
    restoredDestination: NavDestination,
    startDestination: AppNavigationDestination,
) {
    if (startDestination == AppNavigationDestination.Login) {
        returnToLogin()
    } else if (!restoredDestination.isAuthenticatedDestination()) {
        resetBackStack(AppNavigationDestination.Main)
    }
}

private fun NavHostController.returnToLogin() {
    if (
        currentDestination?.hasRoute<AppNavigationDestination.Login>() == true &&
        previousBackStackEntry == null
    ) {
        return
    }
    resetBackStack(AppNavigationDestination.Login)
}

private fun NavHostController.resetBackStack(destination: AppNavigationDestination) {
    navigate(destination) {
        popUpTo(graph.id)
        launchSingleTop = true
    }
}
