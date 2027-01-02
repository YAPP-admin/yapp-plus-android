package com.yapp.plus.data.impromptu

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal suspend fun <T> invokeImpromptuRequest(
    isCreation: Boolean = false,
    block: suspend () -> T,
): YappResult<T, ImpromptuFailure> =
    when (val result = invokeRequest(block)) {
        is NetworkRequestResult.Success -> YappResult.Success(result.data)
        is NetworkRequestResult.Error ->
            YappResult.Failure(result.error.toImpromptuFailure(isCreation))
    }

private suspend fun NetworkRequestError.toImpromptuFailure(isCreation: Boolean): ImpromptuFailure =
    when {
        cause is ImpromptuUploadException -> ImpromptuFailure.UploadFailed
        this is NetworkRequestError.Http -> toHttpFailure()
        isCreation -> ImpromptuFailure.CreationUnconfirmed
        else -> ImpromptuFailure.Unavailable
    }

private suspend fun NetworkRequestError.Http.toHttpFailure(): ImpromptuFailure =
    when (statusCode) {
        HttpStatusCode.BadRequest.value ->
            if (isInvalidPhoto()) ImpromptuFailure.InvalidPhoto else ImpromptuFailure.InvalidRequest
        HttpStatusCode.Unauthorized.value -> ImpromptuFailure.AuthenticationRequired
        HttpStatusCode.Forbidden.value -> ImpromptuFailure.Forbidden
        HttpStatusCode.NotFound.value -> ImpromptuFailure.NotFound
        HttpStatusCode.UnsupportedMediaType.value -> ImpromptuFailure.InvalidPhoto
        else -> ImpromptuFailure.Unavailable
    }

internal suspend fun NetworkRequestError.Http.isInvalidPhoto(): Boolean {
    val body =
        when (val result = invokeRequest { cause.response.bodyAsText() }) {
            is NetworkRequestResult.Success -> result.data
            is NetworkRequestResult.Error -> return false
        }
    return runCatching {
        Json
            .parseToJsonElement(body)
            .jsonObject[ImpromptuApi.ERROR_CODE_FIELD]
            ?.jsonPrimitive
            ?.content == ImpromptuApi.INVALID_PHOTO_ERROR_CODE
    }.getOrDefault(false)
}
