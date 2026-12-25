package com.yapp.plus.feature.splash

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.appversion.repository.AppVersionRepository
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Named

internal const val VERSION_CHECK_TIMEOUT_MS = 5_000L

@HiltViewModel
internal class SplashViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val appVersionRepository: AppVersionRepository,
        @param:Named("installedBuildVersion") private val installedBuildVersion: Long,
    ) : BaseViewModel<SplashUiState, Nothing>(SplashUiState()) {
        init {
            viewModelScope.launch {
                if (requiresUpdate()) {
                    updateState { it.copy(isUpdateRequired = true) }
                } else {
                    restoreSession()
                }
            }
        }

        private suspend fun requiresUpdate(): Boolean =
            try {
                withTimeoutOrNull(VERSION_CHECK_TIMEOUT_MS) {
                    appVersionRepository.fetchMinimumBuildPolicy().requiresUpdate(installedBuildVersion)
                } ?: false
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                false
            }

        private suspend fun restoreSession() {
            val access =
                try {
                    authRepository.restoreSessionAccess()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    SessionAccess.Unavailable
                }
            updateState { it.copy(access = access) }
        }
    }
