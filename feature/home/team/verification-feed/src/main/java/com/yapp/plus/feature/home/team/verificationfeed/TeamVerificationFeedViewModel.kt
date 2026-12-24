package com.yapp.plus.feature.home.team.verificationfeed

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.model.AttendanceUiState
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.attendance.model.TeamVerificationFeed
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class TeamVerificationFeedViewModel
    @Inject
    constructor(
        private val repository: TeamVerificationsRepository,
    ) : BaseViewModel<AttendanceUiState<TeamVerificationFeed>, Nothing>(AttendanceUiState.Loading) {
        private var request: Job? = null

        fun refresh(sessionId: Long) {
            if (request?.isActive == true) return
            request =
                launchRequest(
                    request = { repository.fetchFeed(sessionId) },
                    onStart = { AttendanceUiState.Loading },
                    onSuccess = { _, value ->
                        if (value.items.isEmpty()) {
                            AttendanceUiState.Empty
                        } else {
                            AttendanceUiState.Content(value)
                        }
                    },
                    onFailure = { _, failure ->
                        if (failure == TeamVerificationFailure.NOT_ELIGIBLE) {
                            AttendanceUiState.Inactive
                        } else {
                            AttendanceUiState.Error
                        }
                    },
                )
        }
    }
