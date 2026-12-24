package com.yapp.plus.feature.home.team.verifications

import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.attendance.repository.TeamVerificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
internal class TeamVerificationsBannerViewModel
    @Inject
    constructor(
        private val repository: TeamVerificationsRepository,
    ) : BaseViewModel<Boolean, Nothing>(false) {
        private var request: Job? = null

        fun refresh() {
            if (request?.isActive == true) return
            request =
                launchRequest(
                    request = repository::fetchCurrentWeekProgress,
                    onStart = { it },
                    onSuccess = { _, value -> value != null },
                    onFailure = { _, _ -> false },
                )
        }
    }
