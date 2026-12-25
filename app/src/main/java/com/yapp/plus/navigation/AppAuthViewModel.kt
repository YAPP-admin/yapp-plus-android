package com.yapp.plus.navigation

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.auth.model.AuthFailure
import com.yapp.plus.domain.auth.model.AuthOperationResult
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class AppAuthViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : BaseViewModel<AppAuthUiState, Nothing>(AppAuthUiState()) {
        val refreshRejected = authRepository.observeRefreshRejection()
        val approvalRequired = authRepository.observeApprovalRequired()
        var registrationToken: String? = null
            private set

        suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult {
            val result =
                try {
                    authRepository.authenticateWithGoogle(credential)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    AuthResult.Failed(AuthFailure.Unavailable)
                }
            registrationToken = (result as? AuthResult.SignupRequired)?.registrationToken
            return result
        }

        fun onRegistrationCompleted() {
            registrationToken = null
        }

        fun onSessionAccessChanged(access: SessionAccess) {
            updateState { it.copy(access = access) }
        }

        fun onReviewRequired(access: SessionAccess) {
            registrationToken = null
            updateState { AppAuthUiState(access = access) }
        }

        fun onCheckAgain() {
            if (uiState.value.isReviewBusy) return
            updateState { AppAuthUiState(access = SessionAccess.SignedOut) }
        }

        fun onReviewOperation(withdraw: Boolean) {
            val state = uiState.value
            if (state.access?.requiresReview != true || state.isReviewBusy) return
            updateState { it.copy(isReviewBusy = true, hasReviewOperationFailed = false) }
            viewModelScope.launch {
                val result =
                    try {
                        if (withdraw) authRepository.withdraw() else authRepository.logout()
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        AuthOperationResult.Failure
                    }
                if (result == AuthOperationResult.Success) {
                    updateState { AppAuthUiState(access = SessionAccess.SignedOut) }
                } else {
                    updateState {
                        it.copy(isReviewBusy = false, hasReviewOperationFailed = true)
                    }
                }
            }
        }

        fun onReviewErrorDismissed() {
            updateState { it.copy(hasReviewOperationFailed = false) }
        }

        suspend fun checkMemberAccess(): Boolean {
            if (uiState.value.access != SessionAccess.Approved) return false
            val result =
                try {
                    authRepository.restoreSessionAccess()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    SessionAccess.Unavailable
                }
            if (uiState.value.access != SessionAccess.Approved) return false
            if (result.requiresReview) onReviewRequired(result)
            if (result == SessionAccess.SignedOut) onSessionAccessChanged(result)
            return result == SessionAccess.Approved
        }

        fun onRestoredDestinationValidated() {
            updateState { it.copy(hasValidatedRestoredDestination = true) }
        }
    }
