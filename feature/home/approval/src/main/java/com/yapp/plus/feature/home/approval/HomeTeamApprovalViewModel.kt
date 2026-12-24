package com.yapp.plus.feature.home.approval

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKey
import com.yapp.plus.domain.attendance.repository.TeamAttendanceResultHistoryRepository
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class HomeTeamApprovalViewModel
    @Inject
    constructor(
        private val profile: UserProfileReadRepository,
        private val history: TeamAttendanceResultHistoryRepository,
    ) : BaseViewModel<HomeTeamApprovalUiState, Nothing>(HomeTeamApprovalUiState()) {
        private var loadJob: Job? = null

        fun loadAccount() {
            if (uiState.value.shownResults != null || loadJob?.isActive == true) return
            loadJob =
                viewModelScope.launch {
                    val userId =
                        try {
                            profile.fetchProfile().userId.takeIf { it > 0 } ?: return@launch
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            return@launch
                        }
                    val records =
                        try {
                            history.fetchShown(userId)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            emptyMap()
                        }
                    updateState { HomeTeamApprovalUiState(userId, records) }
                }
        }

        fun markShown(result: TeamAttendanceResultKey) {
            val state = uiState.value
            val userId = state.userId ?: return
            val records = state.shownResults ?: return
            if (records[result.sessionId] == result) return
            updateState { it.copy(shownResults = records + (result.sessionId to result)) }
            viewModelScope.launch {
                try {
                    history.markShown(userId, result)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // The in-memory record prevents repeat presentation during this account session.
                }
            }
        }
    }
