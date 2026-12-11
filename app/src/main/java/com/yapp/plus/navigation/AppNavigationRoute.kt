package com.yapp.plus.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.yapp.plus.domain.notification.model.SettlementNotificationTarget
import com.yapp.plus.feature.setting.SettingsRoute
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
    var splashDestination by remember { mutableStateOf<AppNavigationDestination?>(null) }
    val startDestination = splashDestination
    if (startDestination == null) {
        val context = LocalContext.current
        SplashScreen(
            onOpenMain = { splashDestination = AppNavigationDestination.Main },
            onOpenLogin = { splashDestination = AppNavigationDestination.Login },
            onUpdate = context::openYappStore,
            modifier = modifier,
        )
        return
    }

    val authViewModel: AppAuthViewModel = hiltViewModel()
    val navController = rememberNavController()
    val refreshRejected by authViewModel.refreshRejected.collectAsStateWithLifecycle(false)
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
        if (refreshRejected && isNavigationReady) navController.returnToLogin()
    }

    val canOpenPush =
        isNavigationReady &&
            !refreshRejected &&
            currentEntry?.destination?.isAuthenticatedDestination() == true
    LaunchedEffect(canOpenPush) {
        if (canOpenPush) onSessionReady()
    }

    SettingsRoute(
        onSignedOut = navController::returnToLogin,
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
