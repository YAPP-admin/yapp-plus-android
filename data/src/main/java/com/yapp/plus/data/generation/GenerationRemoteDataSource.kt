package com.yapp.plus.data.generation

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class GenerationRemoteDataSource(
    private val client: HttpClient,
) : GenerationDataSource {
    override suspend fun fetchGenerations(): GenerationListResponse = client.get(GENERATIONS_PATH).body()

    private companion object {
        const val GENERATIONS_PATH = "generations"
    }
}
