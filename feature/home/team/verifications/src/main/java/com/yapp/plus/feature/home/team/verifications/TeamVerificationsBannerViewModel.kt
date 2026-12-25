package com.yapp.plus.feature.home.team.verifications

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.profile.model.MembershipStatus
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.session.repository.SessionScheduleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class TeamVerificationsBannerViewModel
    @Inject
    constructor(
        private val profileRepository: UserProfileReadRepository,
        private val scheduleRepository: SessionScheduleRepository,
    ) : BaseViewModel<Boolean, Nothing>(false) {
        private var request: Job? = null

        fun refresh() {
            if (request?.isActive == true) return
            request =
                viewModelScope.launch {
                    val eligible =
                        try {
                            isEligible()
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (_: Exception) {
                            false
                        }
                    ensureActive()
                    updateState { eligible }
                }
        }

        private suspend fun isEligible(): Boolean {
            val membership = profileRepository.fetchProfile().membership ?: return false
            if (membership.status != MembershipStatus.PLAYER && membership.status != MembershipStatus.STAFF) {
                return false
            }
            if (membership.generationId <= 0L) return false
            val schedule = scheduleRepository.fetchCurrentGenerationSchedule() as? YappResult.Success ?: return false
            return schedule.value.generationId == membership.generationId
        }
    }
