package com.yapp.plus.navigation

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.auth.model.AuthFailure
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

@HiltViewModel
internal class AppAuthViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : BaseViewModel<AppAuthUiState, Nothing>(AppAuthUiState()) {
        val refreshRejected = authRepository.observeRefreshRejection()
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

        fun onRestoredDestinationValidated() {
            updateState { it.copy(hasValidatedRestoredDestination = true) }
        }
    }
