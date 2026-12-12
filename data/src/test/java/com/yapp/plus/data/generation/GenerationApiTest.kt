package com.yapp.plus.data.generation

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.generation.model.Generation
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GenerationApiTest {
    @Test
    fun fetchesAllGenerationsAndMapsGenerationIdsAndDisplayNames() =
        runTest {
            val engine =
                MockEngine { request ->
                    assertEquals(HttpMethod.Get, request.method)
                    assertEquals("/api/generations", request.url.encodedPath)
                    assertEquals(emptySet<String>(), request.url.parameters.names())
                    respond(
                        """{"generations":[{"generationId":29,"generationNumber":29,"generationName":"29기"},{"generationId":28,"generationNumber":28,"generationName":"28기"}]}""",
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }

            apiTestClient(engine).use { client ->
                val result = GenerationRepositoryImpl(GenerationRemoteDataSource(client)).fetchGenerations()

                assertEquals(
                    YappResult.Success(
                        listOf(
                            Generation(id = 29, number = 29, name = "29기"),
                            Generation(id = 28, number = 28, name = "28기"),
                        ),
                    ),
                    result,
                )
            }
        }
}
