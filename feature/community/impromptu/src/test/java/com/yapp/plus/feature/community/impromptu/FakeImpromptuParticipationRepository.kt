package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuParticipationFailure
import com.yapp.plus.domain.impromptu.repository.ImpromptuParticipationRepository
import com.yapp.plus.domain.result.YappResult

internal class FakeImpromptuParticipationRepository : ImpromptuParticipationRepository {
    var joined = 0
    var cancelled = 0
    var join: suspend () -> YappResult<Unit, ImpromptuParticipationFailure> = {
        YappResult.Success(Unit)
    }
    var cancel: suspend () -> YappResult<Unit, ImpromptuParticipationFailure> = {
        YappResult.Success(Unit)
    }

    override suspend fun join(id: Long): YappResult<Unit, ImpromptuParticipationFailure> {
        joined++
        return join()
    }

    override suspend fun cancelParticipation(
        id: Long,
    ): YappResult<
        Unit,
        ImpromptuParticipationFailure,
    > {
        cancelled++
        return cancel()
    }
}
