package com.yapp.plus.data.auth.datasource.session

import com.yapp.plus.core.network.NetworkRequestError
import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.auth.RefreshResult
import com.yapp.plus.core.network.auth.TokenRefresher
import com.yapp.plus.core.network.auth.Tokens
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.data.auth.model.request.SessionRenewalRequest
import com.yapp.plus.data.auth.model.response.auth.AuthRenewalResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

private const val SESSION_RENEWALS_PATH = "auth/session-renewals"

class SessionTokenRemoteDataSource(
    private val httpClient: HttpClient,
) : TokenRefresher {
    override suspend fun refresh(refreshToken: String): RefreshResult {
        val result = invokeRequest { requestRenewal(refreshToken) }
        return when (result) {
            is NetworkRequestResult.Success -> result.data.toRefreshResult()
            is NetworkRequestResult.Error -> handleRefreshFailure(result.error)
        }
    }

    private suspend fun requestRenewal(refreshToken: String): AuthRenewalResponse =
        httpClient
            .post(SESSION_RENEWALS_PATH) {
                contentType(ContentType.Application.Json)
                setBody(SessionRenewalRequest(refreshToken))
            }.body()

    private fun AuthRenewalResponse.toRefreshResult(): RefreshResult {
        val session = session ?: return RefreshResult.Rejected
        val access = session.accessToken.takeIf(String::isNotBlank) ?: return RefreshResult.Rejected
        val refresh = session.refreshToken?.takeIf(String::isNotBlank) ?: return RefreshResult.Rejected
        return RefreshResult.Success(Tokens(access, refresh))
    }

    private fun handleRefreshFailure(error: NetworkRequestError): RefreshResult =
        when (error) {
            is NetworkRequestError.Http -> {
                if (error.statusCode == HttpStatusCode.Unauthorized.value) {
                    RefreshResult.Rejected
                } else {
                    val response = error.cause.response
                    throw ResponseException(response, response.status.description)
                }
            }

            else -> throw error.cause
        }
}
