package com.yapp.plus.data.impromptu

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.profile.model.UserPosition
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

class ImpromptuRemoteDataSourceTest {
    private val clock = Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), ZoneOffset.UTC)

    @Test
    fun readsPreserveDatesOverCapacityAndParticipantIdentity() =
        runTest {
            apiTestClient(
                MockEngine {
                    assertEquals(HttpMethod.Get, it.method)
                    val body =
                        when (it.url.encodedPath) {
                            "/api/impromptus/7" -> DETAIL
                            "/api/impromptus/7/participants" -> PARTICIPANTS
                            "/api/impromptus/7/thumbnail-image" -> IMAGE
                            else -> error("Unexpected path")
                        }
                    respond(body, headers = JSON_HEADERS)
                },
            ).use { api ->
                val source = source(api)
                val detail = source.fetchDetail(7).toDomain()
                assertEquals(LocalDate.of(2027, 1, 2), detail.card.startsDate)
                assertNull(detail.card.startsTime)
                assertNull(detail.openChatUrl)
                assertEquals(31, detail.card.participantCount)
                assertTrue(detail.card.isRecruiting)
                assertEquals(Instant.parse("2027-01-01T09:00:00Z"), detail.recruitmentDeadlineAt)
                val people = source.fetchParticipants(7).toDomain()
                assertEquals(listOf("host", "me", "other"), people.participants.map { it.name })
                assertTrue(people.participants[0].isHost && people.participants[1].isMe)
                assertEquals(
                    listOf(UserPosition.SERVER, null, UserPosition.UNKNOWN),
                    people.participants.map { it.position },
                )
                assertEquals("team", people.participants[1].teamName)
                val image = source.fetchThumbnail(7).toDomain(clock.instant())
                assertEquals("https://images.test/photo?token=a%2Bb", image.url)
                assertEquals(Instant.parse("2027-01-01T00:05:00Z"), image.expiresAt)
            }
        }

    @Test
    fun invalidDetailResponsesFailAndUnsafePhotoFallsBack() =
        runTest {
            val invalid =
                listOf(
                    DETAIL.replace("RECRUITING", "FUTURE"),
                    DETAIL.replace("2027-01-02", "2027-02-30"),
                    DETAIL.replace("\"startsTime\":null,", ""),
                )
            for (body in invalid) {
                mock(body).use { api ->
                    assertTrue(runCatching { source(api).fetchDetail(7).toDomain() }.isFailure)
                }
            }
            val field = "\"thumbnailUrl\""
            val unsafe = DETAIL.replace("$field:null", "$field:\"http://photo.test\"")
            mock(unsafe).use { api ->
                assertNull(
                    source(api)
                        .fetchDetail(7)
                        .toDomain()
                        .card.thumbnailUrl,
                )
            }
        }

    @Test
    fun expiredAndUnsafeImageUrlsFail() =
        runTest {
            val invalid =
                listOf(
                    IMAGE.replace("https://", "http://"),
                    IMAGE.replace("00:05:00", "00:00:00"),
                )
            for (body in invalid) {
                mock(body).use { api ->
                    val image = source(api).fetchThumbnail(7)
                    val result = runCatching { image.toDomain(clock.instant()) }
                    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
                }
            }
        }

    @Test
    fun photoUploadUsesSnapshotChecksumSignedHeadersAndAnonymousClient() =
        runTest {
            val input = "abc".toByteArray()
            val reservations = mutableListOf<HttpRequestData>()
            val uploads = mutableListOf<HttpRequestData>()
            val photo =
                upload(
                    bytes = input,
                    record = {
                        reservations += it
                        input[0] = 'z'.code.toByte()
                    },
                    engine =
                        MockEngine {
                            uploads += it
                            respond("", HttpStatusCode.NoContent)
                        },
                )
            assertEquals("photo-ref", photo.reference)
            assertEquals("2027-01-01T01:00:00Z", photo.reservationExpiresAt)
            val presign = reservations.single()
            assertEquals(HttpMethod.Post, presign.method)
            assertEquals("/api/impromptus/thumbnail-images/presign", presign.url.encodedPath)
            val request = json(presign)
            assertEquals("3", request["sizeBytes"]?.jsonPrimitive?.content)
            assertEquals(CHECKSUM, request["checksumSha256"]?.jsonPrimitive?.content)
            assertEquals(PhotoMimeType.JPEG, request["contentType"]?.jsonPrimitive?.content)
            assertEquals("Bearer test-access", presign.headers[HttpHeaders.Authorization])
            val put = uploads.single()
            assertEquals(HttpMethod.Put, put.method)
            assertNull(put.headers[HttpHeaders.Authorization])
            assertEquals("signed", put.headers["X-Signed"])
            assertEquals(PhotoMimeType.JPEG, put.body.contentType.toString())
            assertEquals("https://uploads.test/photo?token=a%2Bb", put.url.toString())
            assertArrayEquals("abc".toByteArray(), bytes(put))
        }

    @Test
    fun invalidReservationsNeverUpload() =
        runTest {
            val invalid =
                listOf(
                    RESERVATION.replace("https://uploads.test", "http://uploads.test"),
                    RESERVATION.replace("00:05:00", "00:00:00"),
                    RESERVATION.replace("01:00:00", "00:00:00"),
                    RESERVATION.replace("photo-ref", ""),
                )
            for (body in invalid) {
                var puts = 0
                val result =
                    runCatching {
                        upload(
                            response = body,
                            engine =
                                MockEngine {
                                    puts++
                                    respond("")
                                },
                        )
                    }
                assertTrue(result.exceptionOrNull() is IllegalArgumentException)
                assertEquals(0, puts)
            }
        }

    @Test
    fun failedOrRedirectedPutIsUploadFailure() =
        runTest {
            for (status in listOf(HttpStatusCode.Forbidden, HttpStatusCode.TemporaryRedirect)) {
                var puts = 0
                val result =
                    runCatching {
                        upload(
                            engine =
                                MockEngine {
                                    puts++
                                    val redirect = "https://elsewhere.test/photo"
                                    val headers = headersOf(HttpHeaders.Location, redirect)
                                    respond("", status, headers)
                                },
                        )
                    }
                assertTrue(result.exceptionOrNull() is ImpromptuUploadException)
                assertEquals(1, puts)
            }
        }

    @Test
    fun creationPreservesKstFieldsOptionalTimeAndLink() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            mock("""{"id":9}""", HttpStatusCode.Created) { requests += it }.use { api ->
                assertEquals(9L, source(api).create(draft().toRequest()))
                source(api).create(draft().copy(startsTime = LocalTime.of(18, 30)).toRequest())
            }
            assertEquals(HttpMethod.Post, requests[0].method)
            assertEquals("/api/impromptus", requests[0].url.encodedPath)
            val expected =
                """
                {"title":"title","body":"body","thumbnailReference":"photo-ref",
                "startsDate":"2027-01-02","startsTime":null,"recruitmentDeadlineDate":"2027-01-01",
                "recruitmentDeadlineTime":"23:00","capacity":2,"openChatUrl":"open.kakao.com/room"}
                """.trimIndent()
            assertEquals(Json.parseToJsonElement(expected), json(requests[0]))
            assertEquals("18:30", json(requests[1])["startsTime"]?.jsonPrimitive?.content)
        }

    @Test
    fun ambiguousCreateResponseDoesNotResubmit() =
        runTest {
            for (body in listOf("{}", """{"id":0}""", "network", "unexpected-status")) {
                var calls = 0
                apiTestClient(
                    MockEngine {
                        calls++
                        if (body == "network") throw IOException("connection lost")
                        val status =
                            if (body == "unexpected-status") {
                                HttpStatusCode.OK
                            } else {
                                HttpStatusCode.Created
                            }
                        respond(body, status, JSON_HEADERS)
                    },
                ).use { api ->
                    assertTrue(runCatching { source(api).create(draft().toRequest()) }.isFailure)
                    assertEquals(1, calls)
                }
            }
        }

    @Test
    fun cancellationPropagatesFromReadCreateAndPut() =
        runTest {
            for (operation in listOf("read", "create", "put")) {
                apiTestClient(
                    MockEngine {
                        if (operation != "put") throw CancellationException("cancel")
                        respond(RESERVATION, headers = JSON_HEADERS)
                    },
                ).use { api ->
                    val engine = MockEngine { throw CancellationException("cancel") }
                    uploadClient(engine).use { upload ->
                        val source = source(api = api, upload = upload)
                        val bytes = byteArrayOf(1)
                        val result =
                            runCatching {
                                when (operation) {
                                    "read" -> source.fetchDetail(7)
                                    "create" -> source.create(draft().toRequest())
                                    else -> source.uploadThumbnail(PhotoMimeType.JPEG, bytes)
                                }
                            }
                        assertTrue(result.exceptionOrNull() is CancellationException)
                    }
                }
            }
        }

    private fun source(
        api: HttpClient,
        upload: HttpClient = api,
    ) = ImpromptuRemoteDataSource(client = api, uploadClient = upload, clock = clock)

    private fun mock(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        record: (HttpRequestData) -> Unit = {},
    ) = apiTestClient(
        MockEngine {
            record(it)
            respond(body, status, JSON_HEADERS)
        },
    )

    private fun uploadClient(engine: MockEngine) =
        HttpClient(engine) {
            expectSuccess = true
            followRedirects = false
        }

    private suspend fun upload(
        response: String = RESERVATION,
        engine: MockEngine,
        bytes: ByteArray = "abc".toByteArray(),
        record: (HttpRequestData) -> Unit = {},
    ) = mock(response, record = record).use { api ->
        uploadClient(engine).use { upload ->
            source(api = api, upload = upload).uploadThumbnail(PhotoMimeType.JPEG, bytes)
        }
    }

    private fun bytes(request: HttpRequestData): ByteArray {
        val body = request.body as OutgoingContent.ByteArrayContent
        return body.bytes()
    }

    private fun json(request: HttpRequestData): JsonObject =
        Json.parseToJsonElement(bytes(request).decodeToString()).jsonObject

    private fun draft() =
        ImpromptuDraft(
            title = "title",
            body = "body",
            photo = ImpromptuUploadedPhoto("photo-ref", Instant.parse("2027-01-01T01:00:00Z")),
            startsDate = LocalDate.of(2027, 1, 2),
            startsTime = null,
            recruitmentDeadline = LocalDateTime.of(2027, 1, 1, 23, 0),
            capacity = 2,
            openChatUrl = "open.kakao.com/room",
        )

    companion object {
        private val JSON_HEADERS = headersOf(HttpHeaders.ContentType, "application/json")
        private const val CHECKSUM = "ungWv48Bz+pBQUDeXa4iI7ADYaOWF3qctBD/YfIAFa0="
        private val DETAIL =
            """
            {"id":7,"title":"title","body":"body","thumbnailUrl":null,
            "recruitmentStatus":"RECRUITING","startsDate":"2027-01-02","startsTime":null,
            "participantCount":31,"capacity":2,"recruitmentDeadlineAt":"2027-01-01T09:00:00Z",
            "manuallyClosedAt":null,"openChatUrl":null}
            """.trimIndent()
        private val PARTICIPANTS =
            """
            {"participantCount":3,"capacity":2,"participants":[
            {"name":"host","position":"SERVER","isHost":true,"isMe":false,"teamName":null},
            {"name":"me","position":null,"isHost":false,"isMe":true,"teamName":"team"},
            {"name":"other","position":"FUTURE","isHost":false,"isMe":false,"teamName":null}]}
            """.trimIndent()
        private val IMAGE =
            """
            {"url":"https://images.test/photo?token=a%2Bb","expiresAt":"2027-01-01T00:05:00Z"}
            """.trimIndent()
        private val RESERVATION =
            """
            {"reference":"photo-ref","uploadUrl":"https://uploads.test/photo?token=a%2Bb",
            "uploadHeaders":{"Content-Type":"image/jpeg","X-Signed":"signed"},
            "uploadExpiresAt":"2027-01-01T00:05:00Z","reservationExpiresAt":"2027-01-01T01:00:00Z"}
            """.trimIndent()
    }
}
