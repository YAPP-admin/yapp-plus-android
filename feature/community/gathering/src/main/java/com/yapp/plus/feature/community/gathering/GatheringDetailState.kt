package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.gathering.model.GatheringWeek

data class GatheringDetailState(
    val participants: GatheringParticipants? = null,
    val isLoadingParticipants: Boolean = false,
    val participantsFailure: GatheringFailure? = null,
    val weeks: List<GatheringWeek> = emptyList(),
    val canWrite: Boolean = false,
    val activity: GatheringPageState<GatheringPost> = GatheringPageState(),
)
