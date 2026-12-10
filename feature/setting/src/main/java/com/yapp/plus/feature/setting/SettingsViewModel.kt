package com.yapp.plus.feature.setting

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.auth.model.AuthOperationResult
import com.yapp.plus.domain.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SettingsViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : BaseViewModel<SettingsSessionState, Nothing>(SettingsSessionState.Idle) {
        fun logout() {
            performSessionOperation(
                pending = SettingsSessionState.LoggingOut,
                failed = SettingsSessionState.LogoutFailed,
                operation = authRepository::logout,
            )
        }

        fun withdraw() {
            performSessionOperation(
                pending = SettingsSessionState.Withdrawing,
                failed = SettingsSessionState.WithdrawalFailed,
                operation = authRepository::withdraw,
            )
        }

        fun onErrorDismissed() {
            when (uiState.value) {
                SettingsSessionState.LogoutFailed, SettingsSessionState.WithdrawalFailed ->
                    updateState { SettingsSessionState.Idle }
                else -> Unit
            }
        }

        fun onSignOutHandled() {
            if (uiState.value == SettingsSessionState.SignedOut) {
                updateState { SettingsSessionState.Idle }
            }
        }

        private fun performSessionOperation(
            pending: SettingsSessionState,
            failed: SettingsSessionState,
            operation: suspend () -> AuthOperationResult,
        ) {
            if (!canStartOperation()) return
            updateState { pending }
            viewModelScope.launch {
                try {
                    val result = executeSessionOperation(operation)
                    updateState {
                        if (result == AuthOperationResult.Success) {
                            SettingsSessionState.SignedOut
                        } else {
                            failed
                        }
                    }
                } finally {
                    if (uiState.value == pending) {
                        updateState { SettingsSessionState.Idle }
                    }
                }
            }
        }

        private fun canStartOperation(): Boolean =
            when (uiState.value) {
                SettingsSessionState.LoggingOut,
                SettingsSessionState.Withdrawing,
                SettingsSessionState.SignedOut,
                -> false
                else -> true
            }

        private suspend fun executeSessionOperation(
            operation: suspend () -> AuthOperationResult,
        ): AuthOperationResult =
            try {
                operation()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                AuthOperationResult.Failure
            }
    }
