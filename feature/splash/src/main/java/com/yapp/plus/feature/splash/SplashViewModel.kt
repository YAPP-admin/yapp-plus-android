package com.yapp.plus.feature.splash

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SplashViewModel
    @Inject
    constructor(
        authRepository: AuthRepository,
    ) : BaseViewModel<SplashUiState, Nothing>(SplashUiState()) {
        init {
            viewModelScope.launch {
                val hasStoredSession =
                    try {
                        authRepository.hasStoredSession()
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        false
                    }
                updateState { it.copy(hasStoredSession = hasStoredSession) }
            }
        }
    }
