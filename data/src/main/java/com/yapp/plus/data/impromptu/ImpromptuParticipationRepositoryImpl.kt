package com.yapp.plus.data.impromptu

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipationFailure
import com.yapp.plus.domain.impromptu.repository.ImpromptuParticipationRepository
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal class ImpromptuParticipationRepositoryImpl(
    private val source: ImpromptuParticipationDataSource,
) : ImpromptuParticipationRepository {
    override suspend fun join(id: Long) = request(id) { source.join(id) }

    override suspend fun cancelParticipation(id: Long) =
        request(id) {
            source.cancelParticipation(id)
        }

    private suspend fun request(
        id: Long,
        block: suspend () -> Unit,
    ): YappResult<Unit, ImpromptuParticipationFailure> {
        if (id < ImpromptuApi.MIN_ID) {
            return YappResult.Failure(ImpromptuParticipationFailure.InvalidRequest)
        }
        return when (val result = invokeRequest(block)) {
            is NetworkRequestResult.Success -> YappResult.Success(Unit)
            is NetworkRequestResult.Error ->
                YappResult.Failure(
                    result.error.toParticipationFailure(),
                )
        }
    }
}

private suspend fun NetworkRequestError.toParticipationFailure(): ImpromptuParticipationFailure {
    if (this !is NetworkRequestError.Http) return ImpromptuParticipationFailure.Unavailable
    return when (statusCode) {
        HttpStatusCode.BadRequest.value -> ImpromptuParticipationFailure.InvalidRequest
        HttpStatusCode.Unauthorized.value -> ImpromptuParticipationFailure.AuthenticationRequired
        HttpStatusCode.NotFound.value -> ImpromptuParticipationFailure.NotFound
        HttpStatusCode.Forbidden.value ->
            if (participationErrorCode() == HOST_CANNOT_CANCEL) {
                ImpromptuParticipationFailure.HostCannotCancel
            } else {
                ImpromptuParticipationFailure.Forbidden
            }
        HttpStatusCode.Conflict.value ->
            when (participationErrorCode()) {
                ALREADY_PARTICIPATING -> ImpromptuParticipationFailure.AlreadyParticipating
                RECRUITMENT_CLOSED -> ImpromptuParticipationFailure.RecruitmentClosed
                CANCELLATION_CONFLICT -> ImpromptuParticipationFailure.CancellationConflict
                else -> ImpromptuParticipationFailure.Unavailable
            }
        else -> ImpromptuParticipationFailure.Unavailable
    }
}

private suspend fun NetworkRequestError.Http.participationErrorCode(): String? {
    val body =
        when (val result = invokeRequest { cause.response.bodyAsText() }) {
            is NetworkRequestResult.Success -> result.data
            is NetworkRequestResult.Error -> return null
        }
    return runCatching {
        Json
            .parseToJsonElement(body)
            .jsonObject[ImpromptuApi.ERROR_CODE_FIELD]
            ?.jsonPrimitive
            ?.content
    }.getOrNull()
}

private const val ALREADY_PARTICIPATING = "IMPROMPTU_ALREADY_PARTICIPATING"
private const val RECRUITMENT_CLOSED = "IMPROMPTU_RECRUITMENT_CLOSED"
private const val HOST_CANNOT_CANCEL = "IMPROMPTU_HOST_CANNOT_CANCEL"
private const val CANCELLATION_CONFLICT = "IMPROMPTU_CANCELLATION_CONFLICT"
