package com.yapp.plus.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.plus.domain.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class SplashViewModel
    @Inject
    constructor(
        authRepository: AuthRepository,
    ) : ViewModel() {
        val hasStoredSession =
            flow<Boolean?> { emit(authRepository.hasStoredSession()) }
                .catch { cause ->
                    if (cause !is Exception || cause is CancellationException) throw cause
                    emit(false)
                }.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
    }
