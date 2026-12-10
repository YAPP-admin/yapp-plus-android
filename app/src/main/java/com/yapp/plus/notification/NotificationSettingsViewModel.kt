package com.yapp.plus.notification

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.feature.setting.NotificationSettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class NotificationSettingsViewModel
    @Inject
    constructor(
        private val registration: PushRegistration,
    ) : BaseViewModel<NotificationSettingsUiState, Nothing>(NotificationSettingsUiState()) {
        private var request: Job? = null
        private var failedSelection: Boolean? = null

        fun refreshSystemPermission() {
            val enabled = registration.hasPermission()
            updateState {
                NotificationSettingsUiState(
                    isEnabled = enabled,
                    isPermissionGranted = enabled,
                )
            }
            request?.cancel()
            request =
                viewModelScope.launch {
                    try {
                        registration.synchronizeSystemPermission(enabled)
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        // Retry synchronization when the screen resumes again.
                    }
                }
        }

        fun refresh() {
            if (request?.isActive == true) return
            updateState { it.copy(isLoading = true) }
            request =
                viewModelScope.launch {
                    try {
                        val enabled = registration.fetchEnabled()
                        updateState {
                            it.copy(
                                isEnabled = enabled,
                                hasLoadError = false,
                                hasUpdateError = failedSelection != null,
                            )
                        }
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        updateState { it.copy(hasLoadError = true) }
                    } finally {
                        updateState { it.copy(isLoading = false) }
                        updatePermission()
                    }
                }
        }

        fun updateEnabled(enabled: Boolean) {
            if (uiState.value.isUpdating || uiState.value.isEnabled == null) return
            request?.cancel()
            failedSelection = enabled
            updateState {
                it.copy(
                    isLoading = false,
                    isUpdating = true,
                    hasLoadError = false,
                    hasUpdateError = false,
                )
            }
            request =
                viewModelScope.launch {
                    try {
                        registration.updateEnabled(enabled)
                        updateState { it.copy(isEnabled = enabled) }
                        failedSelection = null
                    } catch (exception: CancellationException) {
                        failedSelection = null
                        throw exception
                    } catch (_: Exception) {
                        updateState { it.copy(hasUpdateError = true) }
                    } finally {
                        updateState { it.copy(isUpdating = false) }
                        updatePermission()
                    }
                }
        }

        fun retry() {
            if (uiState.value.hasLoadError) {
                refresh()
                return
            }
            val selection = failedSelection
            if (selection != null) {
                updateEnabled(selection)
            } else {
                refresh()
            }
        }

        private fun updatePermission() {
            updateState { it.copy(isPermissionGranted = registration.hasPermission()) }
        }
    }
