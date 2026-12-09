package com.yapp.plus.data.settlement

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.JsonObject
import java.net.URI

internal suspend inline fun <reified T> HttpClient.settlementPost(
    path: String,
    request: JsonObject,
): T =
    post(path) {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()

internal fun isSecurePhotoUrl(value: String): Boolean =
    runCatching {
        val uri = URI.create(value)
        uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null && uri.fragment == null
    }.getOrDefault(false)
