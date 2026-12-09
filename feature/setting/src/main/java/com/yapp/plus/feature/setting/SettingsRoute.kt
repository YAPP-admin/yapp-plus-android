package com.yapp.plus.feature.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsRoute(
    onSignedOut: () -> Unit,
    notificationSettings: @Composable () -> Unit,
    content: @Composable (settingsScreen: @Composable (onBack: () -> Unit) -> Unit) -> Unit,
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val state by viewModel.sessionState.collectAsStateWithLifecycle()
    LaunchedEffect(state) {
        if (state == SettingsSessionState.SignedOut) {
            onSignedOut()
            viewModel.onSignOutHandled()
        }
    }
    content { onBack ->
        SettingsScreen(
            onBack = onBack,
            onLogout = viewModel::logout,
            onDeleteAccount = viewModel::withdraw,
            isLoggingOut = state == SettingsSessionState.LoggingOut,
            hasLogoutError = state == SettingsSessionState.LogoutFailed,
            onLogoutErrorDismissed = viewModel::onErrorDismissed,
            isDeletingAccount = state == SettingsSessionState.Withdrawing,
            hasDeleteAccountError = state == SettingsSessionState.WithdrawalFailed,
            onDeleteAccountErrorDismissed = viewModel::onErrorDismissed,
            notificationSettings = notificationSettings,
        )
    }
}
