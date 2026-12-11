package com.yapp.plus.data.appversion

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AppVersionRemoteDataSource(
    private val client: HttpClient,
) : AppVersionDataSource {
    override suspend fun fetchMinimumBuildVersion(): Long =
        client
            .get("app-versions/minimum") {
                parameter("platform", "android")
            }.body<MinimumBuildResponse>()
            .toMinimumBuildVersion()
}
