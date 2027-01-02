package com.yapp.plus.domain.impromptu.repository

import com.yapp.plus.domain.impromptu.model.ImpromptuParticipationFailure
import com.yapp.plus.domain.result.YappResult

interface ImpromptuParticipationRepository {
    suspend fun join(id: Long): YappResult<Unit, ImpromptuParticipationFailure>

    suspend fun cancelParticipation(id: Long): YappResult<Unit, ImpromptuParticipationFailure>
}
