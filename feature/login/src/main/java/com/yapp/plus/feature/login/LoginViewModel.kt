package com.yapp.plus.feature.login

import android.app.Activity
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.feature.login.model.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
internal class LoginViewModel
    @Inject
    constructor(
        private val googleLoginCredentialProvider: GoogleLoginCredentialProvider,
    ) : BaseViewModel<LoginUiState, Nothing>(LoginUiState()) {
        suspend fun onGoogleLogin(
            activity: Activity?,
            serverClientId: String,
        ): GoogleLoginCredential? {
            if (uiState.value.isLoginInProgress) return null
            updateState { LoginUiState(isLoginInProgress = true) }
            return try {
                requestGoogleCredential(activity, serverClientId)
            } catch (exception: Exception) {
                handleCredentialRequestFailure(exception)
                null
            } finally {
                updateState { it.copy(isLoginInProgress = false) }
            }
        }

        fun dismissDialog() {
            updateState { it.copy(dialog = null) }
        }

        fun showAuthenticationError() {
            showError()
        }

        private suspend fun requestGoogleCredential(
            activity: Activity?,
            serverClientId: String,
        ): GoogleLoginCredential? {
            val credential =
                withTimeoutOrNull(CREDENTIAL_REQUEST_TIMEOUT_MILLIS) {
                    googleLoginCredentialProvider.getGoogleLoginCredential(activity, serverClientId)
                }
            if (credential == null) showError()
            return credential
        }

        private fun handleCredentialRequestFailure(exception: Exception) {
            when (exception) {
                is GetCredentialCancellationException -> Unit
                is CancellationException -> throw exception
                else -> showError()
            }
        }

        private fun showError() {
            updateState { it.copy(dialog = LoginUiState.Dialog.Error) }
        }

        private companion object {
            const val CREDENTIAL_REQUEST_TIMEOUT_MILLIS = 120_000L
        }
    }
