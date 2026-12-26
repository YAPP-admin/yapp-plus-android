package com.yapp.plus.data.afterparty

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartyScope
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AfterpartyApiTest {
    @Test
    fun mapsSettlementScopeAndServerAvailabilityAndLink() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    when (request.url.encodedPath) {
                        "/api/afterparties" -> {
                            assertEquals("SETTLEMENT", request.url.parameters["scope"])
                            assertEquals("ALL", request.url.parameters["filter"])
                            assertEquals("next", request.url.parameters["cursor"])
                            respond(
                                """{"items":[{"afterpartyId":9,"title":"회식",
                                   "startsAt":"2030-03-23T09:30:00Z","startsAtDisplay":"",
                                   "deadline":"2030-03-22T14:59:00Z","deadlineDisplay":"",
                                   "respondedCount":0,"state":"CLOSED","settlementOpen":true,"response":null}],"nextCursor":null}""",
                                headers = jsonHeaders,
                            )
                        }
                        "/api/afterparties/9" ->
                            respond(
                                """{"afterpartyId":9,"title":"회식","content":"안내",
                                   "startsAt":"2030-03-23T09:30:00Z","startsAtDisplay":"",
                                   "deadline":"2030-03-22T14:59:00Z","deadlineDisplay":"",
                                   "state":"CLOSED","response":"NOT_ATTENDING","attendingCount":0,
                                   "settlementOpen":true,"hyperlink":"https://example.com/party"}""",
                                headers = jsonHeaders,
                            )
                        else -> error(request.url.encodedPath)
                    }
                },
            ).use { client ->
                val repository = AfterpartyRepositoryImpl(AfterpartyRemoteDataSource(client))
                val page = repository.fetchAfterparties(AfterpartyFilter.ALL, "next", AfterpartyScope.SETTLEMENT)
                assertTrue(
                    (page as YappResult.Success)
                        .value.items
                        .single()
                        .settlementOpen,
                )
                assertNull(
                    page.value
                        .items
                        .single()
                        .response,
                )
                val detail = (repository.fetchAfterparty(9) as YappResult.Success).value
                assertTrue(detail.settlementOpen)
                assertEquals("https://example.com/party", detail.hyperlink)
            }
        }

    @Test
    fun mapsAllInvitedListResponsesAndKeepsLegacyOrUnknownResponsesNullable() =
        runTest {
            val responses =
                listOf(
                    "" to null,
                    ""","response":"UNANSWERED" """ to AfterpartyResponse.UNANSWERED,
                    ""","response":"ATTENDING" """ to AfterpartyResponse.ATTENDING,
                    ""","response":"NOT_ATTENDING" """ to AfterpartyResponse.NOT_ATTENDING,
                    ""","response":"UNKNOWN_FUTURE_RESPONSE" """ to null,
                )
            var responseIndex = 0
            apiTestClient(
                MockEngine { request ->
                    assertEquals("/api/afterparties", request.url.encodedPath)
                    assertNull(request.url.parameters["scope"])
                    val field = responses[responseIndex++].first
                    respond(
                        """{"items":[{"afterpartyId":9,"title":"회식",
                           "startsAt":"2030-03-23T09:30:00Z","startsAtDisplay":"",
                           "deadline":"2030-03-22T14:59:00Z","deadlineDisplay":"",
                           "respondedCount":1,"state":"OPEN"$field}],"nextCursor":null}""",
                        headers = jsonHeaders,
                    )
                },
            ).use { client ->
                val repository = AfterpartyRepositoryImpl(AfterpartyRemoteDataSource(client))
                for ((_, expected) in responses) {
                    val page = repository.fetchAfterparties(AfterpartyFilter.OPEN) as YappResult.Success
                    assertEquals(
                        expected,
                        page.value
                            .items
                            .single()
                            .response,
                    )
                }
            }
        }

    @Test
    fun rejectsNonWebAndCredentialBearingLinks() {
        assertTrue(isWebAfterpartyLink("http://example.com"))
        assertTrue(!isWebAfterpartyLink("javascript:alert(1)"))
        assertTrue(!isWebAfterpartyLink("https://user@example.com"))
    }

    @Test
    fun keepsFilterAndOpaqueCursorAndMapsVotingConflict() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    assertEquals("Bearer test-access", request.headers[HttpHeaders.Authorization])
                    when (request.url.encodedPath) {
                        "/api/afterparties" -> {
                            assertEquals("CLOSED", request.url.parameters["filter"])
                            assertEquals("opaque+/=", request.url.parameters["cursor"])
                            respond("""{"items":[],"nextCursor":null}""", headers = jsonHeaders)
                        }
                        "/api/afterparties/9/response" -> {
                            assertEquals(HttpMethod.Put, request.method)
                            assertEquals("""{"response":"ATTENDING"}""", (request.body as TextContent).text)
                            respond(
                                """{"code":"AFTERPARTY_VOTING_CLOSED"}""",
                                status = HttpStatusCode.Conflict,
                                headers = jsonHeaders,
                            )
                        }
                        else -> error(request.url.encodedPath)
                    }
                },
            ).use { client ->
                val repository = AfterpartyRepositoryImpl(AfterpartyRemoteDataSource(client))
                val page = repository.fetchAfterparties(AfterpartyFilter.CLOSED, "opaque+/=")
                assertNull((page as YappResult.Success).value.nextCursor)
                assertEquals(
                    YappResult.Failure(AfterpartyFailure.VotingClosed),
                    repository.updateResponse(9, AfterpartyResponse.ATTENDING),
                )
            }
        }

    @Test
    fun forwardsOpaqueCursorOnlyWhenCallerRequestsAnotherPage() =
        runTest {
            val cursors = mutableListOf<String?>()
            apiTestClient(
                MockEngine { request ->
                    assertEquals("/api/afterparties", request.url.encodedPath)
                    assertEquals("CLOSED", request.url.parameters["filter"])
                    val cursor = request.url.parameters["cursor"]
                    cursors.add(cursor)
                    when (cursor) {
                        null -> respond("""{"items":[],"nextCursor":"opaque+/="}""", headers = jsonHeaders)
                        "opaque+/=" -> respond("""{"items":[],"nextCursor":null}""", headers = jsonHeaders)
                        else -> error("Unexpected cursor: $cursor")
                    }
                },
            ).use { client ->
                val repository = AfterpartyRepositoryImpl(AfterpartyRemoteDataSource(client))

                val first = repository.fetchAfterparties(AfterpartyFilter.CLOSED)
                assertTrue(first is YappResult.Success && first.value.nextCursor == "opaque+/=")
                assertEquals(listOf<String?>(null), cursors)

                val next = repository.fetchAfterparties(AfterpartyFilter.CLOSED, "opaque+/=")
                assertTrue(next is YappResult.Success && next.value.nextCursor == null)
                assertEquals(listOf(null, "opaque+/="), cursors)
            }
        }

    @Test
    fun mapsHttpAndNetworkFailuresToDomainFailures() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    when (request.url.encodedPath) {
                        "/api/afterparties/9" ->
                            respond(
                                """{"code":"AFTERPARTY_RESPONSE_REQUIRED"}""",
                                status = HttpStatusCode.Forbidden,
                                headers = jsonHeaders,
                            )
                        "/api/afterparties/10" -> throw IOException("offline")
                        else -> error(request.url.encodedPath)
                    }
                },
            ).use { client ->
                val repository = AfterpartyRepositoryImpl(AfterpartyRemoteDataSource(client))
                assertEquals(
                    YappResult.Failure(AfterpartyFailure.ResponseRequired),
                    repository.fetchAfterparty(9),
                )
                assertEquals(
                    YappResult.Failure(AfterpartyFailure.Unavailable),
                    repository.fetchAfterparty(10),
                )
            }
        }

    @Test
    fun doesNotMapCancellationToANetworkFailure() =
        runTest {
            apiTestClient(
                MockEngine { throw CancellationException("cancelled request") },
            ).use { client ->
                val repository = AfterpartyRepositoryImpl(AfterpartyRemoteDataSource(client))
                val error = runCatching { repository.fetchAfterparty(9) }.exceptionOrNull()
                assertTrue(error is CancellationException)
            }
        }
}

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
