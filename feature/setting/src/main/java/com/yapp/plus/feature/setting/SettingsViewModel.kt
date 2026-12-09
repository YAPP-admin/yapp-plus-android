package com.yapp.plus.feature.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.plus.domain.auth.AuthOperationResult
import com.yapp.plus.domain.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SettingsViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val mutableSessionState = MutableStateFlow(SettingsSessionState.Idle)
        val sessionState = mutableSessionState.asStateFlow()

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
            when (mutableSessionState.value) {
                SettingsSessionState.LogoutFailed, SettingsSessionState.WithdrawalFailed ->
                    mutableSessionState.value = SettingsSessionState.Idle
                else -> Unit
            }
        }

        fun onSignOutHandled() {
            if (mutableSessionState.value == SettingsSessionState.SignedOut) {
                mutableSessionState.value = SettingsSessionState.Idle
            }
        }

        private fun performSessionOperation(
            pending: SettingsSessionState,
            failed: SettingsSessionState,
            operation: suspend () -> AuthOperationResult,
        ) {
            if (!canStartOperation()) return
            mutableSessionState.value = pending
            viewModelScope.launch {
                try {
                    val result = executeSessionOperation(operation)
                    mutableSessionState.value =
                        if (result == AuthOperationResult.Success) {
                            SettingsSessionState.SignedOut
                        } else {
                            failed
                        }
                } finally {
                    if (mutableSessionState.value == pending) {
                        mutableSessionState.value = SettingsSessionState.Idle
                    }
                }
            }
        }

        private fun canStartOperation(): Boolean =
            when (mutableSessionState.value) {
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
