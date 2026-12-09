package com.yapp.plus.navigation

import androidx.lifecycle.ViewModel
import com.yapp.plus.domain.auth.AuthFailure
import com.yapp.plus.domain.auth.AuthRepository
import com.yapp.plus.domain.auth.AuthResult
import com.yapp.plus.domain.auth.GoogleLoginCredential
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

@HiltViewModel
internal class AppAuthViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        val refreshRejected = authRepository.observeRefreshRejection()
        var registrationToken: String? = null
            private set
        var hasValidatedRestoredDestination = false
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
            hasValidatedRestoredDestination = true
        }
    }
