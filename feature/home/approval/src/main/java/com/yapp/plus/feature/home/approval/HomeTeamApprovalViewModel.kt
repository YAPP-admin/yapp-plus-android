package com.yapp.plus.feature.home.approval

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.core.ui.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

private const val ACKNOWLEDGED_TEAM_APPROVAL_SESSIONS = "acknowledgedTeamApprovalSessions"

@HiltViewModel
internal class HomeTeamApprovalViewModel
    @Inject
    constructor(
        private val savedStateHandle: SavedStateHandle,
    ) : BaseViewModel<HomeTeamApprovalUiState, Nothing>(
            HomeTeamApprovalUiState(
                acknowledgedSessions =
                    savedStateHandle.get<LongArray>(ACKNOWLEDGED_TEAM_APPROVAL_SESSIONS)?.toList().orEmpty(),
            ),
        ) {
        fun acknowledge(sessionId: Long) {
            val sessions = uiState.value.acknowledgedSessions
            if (sessionId in sessions) return
            val updated = sessions + sessionId
            savedStateHandle[ACKNOWLEDGED_TEAM_APPROVAL_SESSIONS] = updated.toLongArray()
            updateState { it.copy(acknowledgedSessions = updated) }
        }
    }
