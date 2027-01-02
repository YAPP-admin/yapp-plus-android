package com.yapp.plus.data.impromptu

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.http.HttpStatusCode

internal class ImpromptuParticipationRemoteDataSource(
    private val client: HttpClient,
) : ImpromptuParticipationDataSource {
    override suspend fun join(id: Long) {
        val response = client.post(ImpromptuApi.participantsPath(id))
        check(response.status == HttpStatusCode.NoContent)
    }

    override suspend fun cancelParticipation(id: Long) {
        val response = client.delete(ImpromptuApi.myParticipationPath(id))
        check(response.status == HttpStatusCode.NoContent)
    }
}
