package com.yapp.plus.data.impromptu

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ImpromptuRepositoryHttpTest {
    @Test
    fun confirmedHttpErrorsHaveSameMeaningForReadAndCreate() =
        runTest {
            val cases =
                mapOf(
                    HttpStatusCode.BadRequest to ImpromptuFailure.InvalidRequest,
                    HttpStatusCode.Unauthorized to ImpromptuFailure.AuthenticationRequired,
                    HttpStatusCode.Forbidden to ImpromptuFailure.Forbidden,
                    HttpStatusCode.NotFound to ImpromptuFailure.NotFound,
                    HttpStatusCode.UnsupportedMediaType to ImpromptuFailure.InvalidPhoto,
                    HttpStatusCode.ServiceUnavailable to ImpromptuFailure.Unavailable,
                )
            for ((status, failure) in cases) {
                var calls = 0
                apiTestClient(
                    MockEngine {
                        calls++
                        respond("{}", status, JSON_HEADERS)
                    },
                ).use { client ->
                    val repository = repository(client)
                    val expected = YappResult.Failure(failure)
                    assertEquals(expected, repository.fetchDetail(ImpromptuTestFixtures.ID))
                    assertEquals(expected, repository.createImpromptu(ImpromptuTestFixtures.DRAFT))
                    assertEquals(2, calls)
                }
            }
        }

    @Test
    fun invalidPhotoCodeMapsOnlyBadRequestAndNeverOverridesAuthorization() =
        runTest {
            val cases =
                mapOf(
                    HttpStatusCode.BadRequest to ImpromptuFailure.InvalidPhoto,
                    HttpStatusCode.Unauthorized to ImpromptuFailure.AuthenticationRequired,
                    HttpStatusCode.Forbidden to ImpromptuFailure.Forbidden,
                )
            for ((status, failure) in cases) {
                val engine = MockEngine { respond(INVALID_PHOTO_BODY, status, JSON_HEADERS) }
                apiTestClient(engine).use {
                    val result = repository(it).createImpromptu(ImpromptuTestFixtures.DRAFT)
                    assertEquals(YappResult.Failure(failure), result)
                }
            }
        }

    @Test
    fun malformedErrorBodyPreservesConfirmedStatus() =
        runTest {
            val bodies = listOf("invalid", """{"code":null}""", """{"code":{}}""")
            for (body in bodies) {
                apiTestClient(
                    MockEngine { respond(body, HttpStatusCode.BadRequest, JSON_HEADERS) },
                ).use { client ->
                    val result = repository(client).createImpromptu(ImpromptuTestFixtures.DRAFT)
                    assertEquals(YappResult.Failure(ImpromptuFailure.InvalidRequest), result)
                }
            }
        }

    @Test
    fun malformedOrUnexpectedCreationSuccessIsUnconfirmedWithoutRetry() =
        runTest {
            val cases =
                listOf(
                    HttpStatusCode.Created to "{}",
                    HttpStatusCode.Created to """{"id":0}""",
                    HttpStatusCode.OK to """{"id":9}""",
                )
            for ((status, body) in cases) {
                var calls = 0
                apiTestClient(
                    MockEngine {
                        calls++
                        respond(body, status, JSON_HEADERS)
                    },
                ).use { client ->
                    val result = repository(client).createImpromptu(ImpromptuTestFixtures.DRAFT)
                    assertEquals(YappResult.Failure(ImpromptuFailure.CreationUnconfirmed), result)
                    assertEquals(1, calls)
                }
            }
        }

    @Test
    fun presignAuthorizationFailureAndPutFailureRemainDistinct() =
        runTest {
            for (isPresignSuccessful in listOf(false, true)) {
                var putCalls = 0
                apiTestClient(
                    MockEngine {
                        if (isPresignSuccessful) {
                            val body = Json.encodeToString(ImpromptuTestFixtures.RESERVATION)
                            respond(body, headers = JSON_HEADERS)
                        } else {
                            respond("{}", HttpStatusCode.Unauthorized, JSON_HEADERS)
                        }
                    },
                ).use { client ->
                    HttpClient(
                        MockEngine {
                            putCalls++
                            respond("", HttpStatusCode.Unauthorized)
                        },
                    ) {
                        expectSuccess = true
                        followRedirects = false
                    }.use { upload ->
                        val repository = repository(client = client, upload = upload)
                        val result = repository.uploadThumbnail(PhotoMimeType.JPEG, byteArrayOf(1))
                        val expected =
                            if (isPresignSuccessful) {
                                ImpromptuFailure.UploadFailed
                            } else {
                                ImpromptuFailure.AuthenticationRequired
                            }
                        assertEquals(YappResult.Failure(expected), result)
                        assertEquals(if (isPresignSuccessful) 1 else 0, putCalls)
                    }
                }
            }
        }

    private fun repository(
        client: HttpClient,
        upload: HttpClient = client,
    ) = ImpromptuRepositoryImpl(
        ImpromptuRemoteDataSource(
            client = client,
            uploadClient = upload,
            clock = ImpromptuTestFixtures.CLOCK,
        ),
        ImpromptuTestFixtures.CLOCK,
    )

    private companion object {
        const val INVALID_PHOTO_BODY = """{"code":"INVALID_IMPROMPTU_PHOTO"}"""
        val JSON_HEADERS =
            headersOf(
                HttpHeaders.ContentType,
                ContentType.Application.Json.toString(),
            )
    }
}
