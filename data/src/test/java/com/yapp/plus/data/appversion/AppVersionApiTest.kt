package com.yapp.plus.data.appversion

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionApiTest {
    @Test
    fun requestsAndroidPolicyWithoutAuthenticationAndPreservesLongBuilds() =
        runTest {
            client(
                MockEngine { request ->
                    assertEquals(HttpMethod.Get, request.method)
                    assertEquals("/api/app-versions/minimum", request.url.encodedPath)
                    assertEquals(setOf("platform"), request.url.parameters.names())
                    assertEquals("android", request.url.parameters["platform"])
                    assertNull(request.headers[HttpHeaders.Authorization])
                    respond(
                        """{"platform":"android","minimumBuildVersion":9223372036854775807}""",
                        headers = jsonHeaders,
                    )
                },
            ).use {
                assertEquals(Long.MAX_VALUE, repository(it).fetchMinimumBuildPolicy().minimumBuildVersion)
            }
        }

    @Test
    fun doesNotCachePolicyBetweenReads() =
        runTest {
            var minimum = 9L
            client(
                MockEngine {
                    respond(
                        """{"platform":"android","minimumBuildVersion":$minimum}""",
                        headers = jsonHeaders,
                    )
                },
            ).use {
                assertEquals(9L, repository(it).fetchMinimumBuildPolicy().minimumBuildVersion)
                minimum = 0L
                assertEquals(0L, repository(it).fetchMinimumBuildPolicy().minimumBuildVersion)
            }
        }

    @Test
    fun invalidPolicyAndHttpFailuresRemainFailures() =
        runTest {
            val cases =
                listOf(
                    """{"platform":"ios","minimumBuildVersion":10}""" to HttpStatusCode.OK,
                    """{"platform":"android","minimumBuildVersion":-1}""" to HttpStatusCode.OK,
                    """{"platform":"android"}""" to HttpStatusCode.OK,
                    "{}" to HttpStatusCode.ServiceUnavailable,
                    "{}" to HttpStatusCode.NotFound,
                )
            for ((body, status) in cases) {
                client(MockEngine { respond(body, status, headers = jsonHeaders) }).use {
                    assertTrue(runCatching { repository(it).fetchMinimumBuildPolicy() }.isFailure)
                }
            }
        }

    @Test
    fun cancellationIsNeverConvertedToAPolicy() =
        runTest {
            val source =
                object : AppVersionDataSource {
                    override suspend fun fetchMinimumBuildVersion(): Long = throw CancellationException()
                }
            val failure = runCatching { AppVersionRepositoryImpl(source).fetchMinimumBuildPolicy() }.exceptionOrNull()
            assertTrue(failure is CancellationException)
        }

    private fun client(engine: MockEngine): HttpClient =
        HttpClient(engine) {
            expectSuccess = true
            install(DefaultRequest) { url("https://api.test/api/") }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }

    private fun repository(client: HttpClient): AppVersionRepositoryImpl =
        AppVersionRepositoryImpl(AppVersionRemoteDataSource(client))

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
}
