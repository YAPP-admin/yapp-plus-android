package com.yapp.plus.data.afterparty

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.ParametersBuilder
import io.ktor.http.contentType
import kotlinx.serialization.json.JsonObject

internal suspend inline fun <reified T> HttpClient.afterpartyGet(
    path: String,
    crossinline query: ParametersBuilder.() -> Unit = {},
): T = get(path) { url { parameters.query() } }.body()

internal suspend inline fun <reified T> HttpClient.afterpartyPut(
    path: String,
    request: JsonObject,
): T =
    put(path) {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()
