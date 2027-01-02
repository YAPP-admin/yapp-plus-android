package com.yapp.plus.data.impromptu

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipationFailure
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ImpromptuParticipationRepositoryTest {
    @Test fun postsAndDeletesAuthenticatedEmptyRequestsAndAcceptsOnlyNoContent() =
        runTest {
            val methods = mutableListOf<HttpMethod>()
            val paths = mutableListOf<String>()
            apiTestClient(
                MockEngine { request ->
                    methods += request.method
                    paths += request.url.encodedPath
                    assertEquals("Bearer test-access", request.headers[HttpHeaders.Authorization])
                    assertNull(request.body.contentType)
                    assertEquals(0L, request.body.contentLength ?: 0L)
                    respond("", HttpStatusCode.NoContent)
                },
            ).use { client ->
                val repository =
                    ImpromptuParticipationRepositoryImpl(
                        ImpromptuParticipationRemoteDataSource(client),
                    )
                assertEquals(YappResult.Success(Unit), repository.join(7))
                assertEquals(YappResult.Success(Unit), repository.cancelParticipation(7))
            }
            assertEquals(listOf(HttpMethod.Post, HttpMethod.Delete), methods)
            assertEquals(
                listOf("/api/impromptus/7/participants", "/api/impromptus/7/participants/me"),
                paths,
            )
        }

    @Test fun rejectsInvalidIdsWithoutSendingRequests() =
        runTest {
            var calls = 0
            apiTestClient(
                MockEngine {
                    calls++
                    respond("", HttpStatusCode.NoContent)
                },
            ).use { client ->
                val repository =
                    ImpromptuParticipationRepositoryImpl(
                        ImpromptuParticipationRemoteDataSource(client),
                    )
                for (id in listOf(0L, -1L, Long.MIN_VALUE)) {
                    val failure = YappResult.Failure(ImpromptuParticipationFailure.InvalidRequest)
                    assertEquals(failure, repository.join(id))
                    assertEquals(failure, repository.cancelParticipation(id))
                }
            }
            assertEquals(0, calls)
        }

    @Test fun mapsConfirmedStatusesBeforeApplicationErrorCodes() =
        runTest {
            val statuses =
                mapOf(
                    HttpStatusCode.BadRequest to ImpromptuParticipationFailure.InvalidRequest,
                    HttpStatusCode.Unauthorized to
                        ImpromptuParticipationFailure.AuthenticationRequired,
                    HttpStatusCode.Forbidden to ImpromptuParticipationFailure.Forbidden,
                    HttpStatusCode.NotFound to ImpromptuParticipationFailure.NotFound,
                    HttpStatusCode.ServiceUnavailable to ImpromptuParticipationFailure.Unavailable,
                )
            for ((status, reason) in statuses) {
                assertFailure(status, "IMPROMPTU_RECRUITMENT_CLOSED", reason)
            }
        }

    @Test fun preservesParticipationConflictsAndHostCancellationFailure() =
        runTest {
            val conflicts =
                mapOf(
                    "IMPROMPTU_ALREADY_PARTICIPATING" to
                        ImpromptuParticipationFailure.AlreadyParticipating,
                    "IMPROMPTU_RECRUITMENT_CLOSED" to
                        ImpromptuParticipationFailure.RecruitmentClosed,
                    "IMPROMPTU_CANCELLATION_CONFLICT" to
                        ImpromptuParticipationFailure.CancellationConflict,
                )
            for ((code, reason) in conflicts) assertFailure(HttpStatusCode.Conflict, code, reason)
            assertFailure(
                HttpStatusCode.Forbidden,
                "IMPROMPTU_HOST_CANNOT_CANCEL",
                ImpromptuParticipationFailure.HostCannotCancel,
            )
        }

    @Test fun malformedErrorsAndUnexpectedSuccessNeverRetry() =
        runTest {
            val engines =
                listOf(
                    MockEngine { respond("invalid", HttpStatusCode.Conflict) },
                    MockEngine { respond("{\"code\":{}}", HttpStatusCode.Conflict) },
                    MockEngine { respond("", HttpStatusCode.OK) },
                )
            for (engine in engines) {
                apiTestClient(engine).use { client ->
                    val repository =
                        ImpromptuParticipationRepositoryImpl(
                            ImpromptuParticipationRemoteDataSource(client),
                        )
                    val failure = YappResult.Failure(ImpromptuParticipationFailure.Unavailable)
                    assertEquals(failure, repository.join(7))
                    assertEquals(failure, repository.cancelParticipation(7))
                    assertEquals(2, engine.requestHistory.size)
                }
            }
        }

    @Test fun ioFailureNeverRetries() =
        runTest {
            var calls = 0
            apiTestClient(
                MockEngine {
                    calls++
                    throw IOException("disconnected")
                },
            ).use { client ->
                val repository =
                    ImpromptuParticipationRepositoryImpl(
                        ImpromptuParticipationRemoteDataSource(client),
                    )
                val failure = YappResult.Failure(ImpromptuParticipationFailure.Unavailable)
                assertEquals(failure, repository.join(7))
                assertEquals(1, calls)
                assertEquals(failure, repository.cancelParticipation(7))
                assertEquals(2, calls)
            }
        }

    @Test fun cancellationPropagates() =
        runTest {
            val source =
                object : ImpromptuParticipationDataSource {
                    override suspend fun join(id: Long): Unit = throw CancellationException()

                    override suspend fun cancelParticipation(id: Long): Unit =
                        throw CancellationException("cancel participation request")
                }
            val repository = ImpromptuParticipationRepositoryImpl(source)
            assertTrue(
                runCatching { repository.join(7) }.exceptionOrNull() is CancellationException,
            )
            assertTrue(
                runCatching {
                    repository.cancelParticipation(
                        7,
                    )
                }.exceptionOrNull() is CancellationException,
            )
        }

    private suspend fun assertFailure(
        status: HttpStatusCode,
        code: String,
        reason: ImpromptuParticipationFailure,
    ) {
        apiTestClient(
            MockEngine {
                respond(
                    "{\"code\":\"$code\"}",
                    status,
                    headersOf(HttpHeaders.ContentType, "application/json"),
                )
            },
        ).use { client ->
            val repository =
                ImpromptuParticipationRepositoryImpl(
                    ImpromptuParticipationRemoteDataSource(client),
                )
            assertEquals(YappResult.Failure(reason), repository.join(7))
            assertEquals(YappResult.Failure(reason), repository.cancelParticipation(7))
        }
    }
}
