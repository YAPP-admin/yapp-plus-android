package com.yapp.plus.data.afterparty

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal suspend fun <T> invokeAfterpartyRequest(call: suspend () -> T): YappResult<T, AfterpartyFailure> =
    when (val result = invokeRequest(call)) {
        is NetworkRequestResult.Success -> YappResult.Success(result.data)
        is NetworkRequestResult.Error -> YappResult.Failure(result.error.toAfterpartyFailure())
    }

private suspend fun NetworkRequestError.toAfterpartyFailure(): AfterpartyFailure =
    when (this) {
        is NetworkRequestError.Http -> cause.toAfterpartyFailure()
        else -> AfterpartyFailure.Unavailable
    }

private suspend fun ResponseException.toAfterpartyFailure(): AfterpartyFailure {
    val body = response.bodyAsText()
    val code =
        runCatching {
            Json
                .parseToJsonElement(body)
                .jsonObject["code"]
                ?.jsonPrimitive
                ?.content
        }.getOrNull()
    return when (code) {
        "INVALID_AFTERPARTY_REQUEST", "INVALID_SETTLEMENT_REQUEST" -> AfterpartyFailure.InvalidRequest
        "AFTERPARTY_RESPONSE_REQUIRED" -> AfterpartyFailure.ResponseRequired
        "AFTERPARTY_VOTING_CLOSED" -> AfterpartyFailure.VotingClosed
        "SETTLEMENT_REVISION_CONFLICT" -> AfterpartyFailure.RevisionConflict
        "SETTLEMENT_FINANCIAL_EDIT_LOCKED" -> AfterpartyFailure.FinancialEditLocked
        else ->
            when (response.status.value) {
                401 -> AfterpartyFailure.AuthenticationRequired
                403 -> AfterpartyFailure.Forbidden
                404 -> AfterpartyFailure.NotFound
                else -> AfterpartyFailure.Unavailable
            }
    }
}
