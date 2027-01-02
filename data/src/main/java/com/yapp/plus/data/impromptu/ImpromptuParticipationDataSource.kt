package com.yapp.plus.data.impromptu

internal interface ImpromptuParticipationDataSource {
    suspend fun join(id: Long)

    suspend fun cancelParticipation(id: Long)
}
