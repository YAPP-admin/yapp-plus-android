package com.yapp.plus.data.gathering

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class GatheringRemoteDataSourceTest {
    @Test fun listPreservesFilterAndOpaqueCursor() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            val client = client("""{"items":[],"nextCursor":"next"}""") { requests += it }
            try {
                val response = GatheringRemoteDataSource(client).fetchGatherings("GATHERING", "a+b/=")
                assertEquals("next", response.nextCursor)
                val request = requests.single()
                assertEquals("/api/gatherings", request.url.encodedPath)
                assertEquals("GATHERING", request.url.parameters["filter"])
                assertEquals("a+b/=", request.url.parameters["cursor"])
                assertEquals(HttpMethod.Get, request.method)
            } finally {
                client.close()
            }
        }

    @Test fun likeUsesPutAndDeleteAndReturnsPublishedResponse() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            val client = client("""{"likedByMe":false,"likeCount":4}""") { requests += it }
            try {
                val source = GatheringRemoteDataSource(client)
                source.changeLike(id = 1, postId = 7, isLiked = true)
                val result = source.changeLike(id = 1, postId = 7, isLiked = false)
                assertFalse(result.likedByMe)
                assertEquals(4L, result.likeCount)
                assertEquals(listOf(HttpMethod.Put, HttpMethod.Delete), requests.map { it.method })
                assertEquals(setOf("/api/gatherings/1/posts/7/likes/me"), requests.map { it.url.encodedPath }.toSet())
            } finally {
                client.close()
            }
        }

    @Test fun commentListUsesPostPathAndCursor() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            val client = client("""{"items":[],"nextCursor":null}""") { requests += it }
            try {
                val response = GatheringRemoteDataSource(client).fetchComments(1, 7, "cursor")
                assertNull(response.nextCursor)
                assertEquals("/api/gatherings/1/posts/7/comments", requests.single().url.encodedPath)
                assertEquals("cursor", requests.single().url.parameters["cursor"])
            } finally {
                client.close()
            }
        }

    @Test fun deleteUsesDeleteAndAcceptsOnlyNoContent() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            val client = client("", HttpStatusCode.NoContent) { requests += it }
            try {
                GatheringRemoteDataSource(client).deletePost(1, 7)
                assertEquals(HttpMethod.Delete, requests.single().method)
                assertEquals("/api/gatherings/1/posts/7", requests.single().url.encodedPath)
            } finally {
                client.close()
            }
            val invalid = client("{}")
            try {
                GatheringRemoteDataSource(invalid).deletePost(1, 7)
                fail("Delete must require 204")
            } catch (_: IllegalStateException) {
                // A successful HTTP response with the wrong status is not a successful deletion.
            } finally {
                invalid.close()
            }
        }

    @Test fun httpFailureAndCancellationPropagateToRepositoryBoundary() =
        runTest {
            val forbidden = client("{}", HttpStatusCode.Forbidden)
            try {
                GatheringRemoteDataSource(forbidden).fetchActivity(1, null)
                fail("HTTP failure must propagate")
            } catch (_: ClientRequestException) {
                // The repository maps this response to the domain failure.
            } finally {
                forbidden.close()
            }
            val cancelled = HttpClient(MockEngine { throw CancellationException("cancel") })
            try {
                GatheringRemoteDataSource(cancelled).fetchPost(1, 7)
                fail("Cancellation must propagate")
            } catch (_: CancellationException) {
                // Caller cancellation must not be converted into data.
            } finally {
                cancelled.close()
            }
        }

    @Test fun nullableFieldsAreRequiredByPublishedSchema() {
        val json = Json { ignoreUnknownKeys = true }
        val page = json.decodeFromString<GatheringListResponse>("""{"items":[],"nextCursor":null}""")
        assertNull(page.nextCursor)
        try {
            json.decodeFromString<GatheringListResponse>("""{"items":[]}""")
            fail("A missing required nullable field must fail decoding")
        } catch (_: SerializationException) {
            // Missing and explicit null have different contracts.
        }
    }

    private fun client(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        onRequest: (HttpRequestData) -> Unit = {},
    ): HttpClient =
        HttpClient(
            MockEngine { request ->
                onRequest(request)
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            },
        ) {
            expectSuccess = true
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            defaultRequest { url("https://api.test/api/") }
        }
}
