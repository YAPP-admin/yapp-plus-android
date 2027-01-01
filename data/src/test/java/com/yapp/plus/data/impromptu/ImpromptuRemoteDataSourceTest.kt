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
import io.ktor.http.ContentType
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
    private val clock = Clock.fixed(Instant.parse(NOW), ZoneOffset.UTC)

    @Test
    fun readsPreserveDatesOverCapacityAndParticipantIdentity() =
        runTest {
            apiTestClient(
                MockEngine {
                    assertEquals(HttpMethod.Get, it.method)
                    val body =
                        when (it.url.encodedPath) {
                            DETAIL_PATH -> DETAIL
                            PARTICIPANTS_PATH -> PARTICIPANTS
                            THUMBNAIL_PATH -> IMAGE
                            else -> error(UNEXPECTED_PATH_MESSAGE)
                        }
                    respond(body, headers = JSON_HEADERS)
                },
            ).use { api ->
                val source = source(api)
                val detail = source.fetchDetail(IMPROMPTU_ID).toDomain()
                assertEquals(STARTS_DATE, detail.card.startsDate)
                assertNull(detail.card.startsTime)
                assertNull(detail.openChatUrl)
                assertEquals(31, detail.card.participantCount)
                assertTrue(detail.card.isRecruiting)
                assertEquals(Instant.parse("2027-01-01T09:00:00Z"), detail.recruitmentDeadlineAt)
                val people = source.fetchParticipants(IMPROMPTU_ID).toDomain()
                assertEquals(listOf("host", "me", "other"), people.participants.map { it.name })
                assertTrue(people.participants[0].isHost && people.participants[1].isMe)
                assertEquals(
                    listOf(UserPosition.SERVER, null, UserPosition.UNKNOWN),
                    people.participants.map { it.position },
                )
                assertEquals("team", people.participants[1].teamName)
                val image = source.fetchThumbnail(IMPROMPTU_ID).toDomain(clock.instant())
                assertEquals(IMAGE_URL, image.url)
                assertEquals(Instant.parse(IMAGE_EXPIRES_AT), image.expiresAt)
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
                    val result = runCatching { source(api).fetchDetail(IMPROMPTU_ID).toDomain() }
                    assertTrue(result.isFailure)
                }
            }
            val field = "\"thumbnailUrl\""
            val unsafe = DETAIL.replace("$field:null", "$field:\"http://photo.test\"")
            mock(unsafe).use { api ->
                assertNull(
                    source(api)
                        .fetchDetail(IMPROMPTU_ID)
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
                    IMAGE.replace(IMAGE_EXPIRES_AT, NOW),
                )
            for (body in invalid) {
                mock(body).use { api ->
                    val image = source(api).fetchThumbnail(IMPROMPTU_ID)
                    val result = runCatching { image.toDomain(clock.instant()) }
                    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
                }
            }
        }

    @Test
    fun photoUploadUsesSnapshotChecksumSignedHeadersAndAnonymousClient() =
        runTest {
            val input = PHOTO_CONTENT.toByteArray()
            val reservations = mutableListOf<HttpRequestData>()
            val uploads = mutableListOf<HttpRequestData>()
            val photo =
                upload(
                    bytes = input,
                    record = {
                        reservations += it
                        input[0] = MUTATED_PHOTO_CHARACTER.code.toByte()
                    },
                    engine =
                        MockEngine {
                            uploads += it
                            respond("", HttpStatusCode.NoContent)
                        },
                )
            assertEquals(PHOTO_REFERENCE, photo.reference)
            assertEquals(RESERVATION_EXPIRES_AT, photo.reservationExpiresAt)
            val presign = reservations.single()
            assertEquals(HttpMethod.Post, presign.method)
            assertEquals(PRESIGN_PATH, presign.url.encodedPath)
            assertEquals(Json.parseToJsonElement(EXPECTED_PRESIGN_REQUEST), json(presign))
            assertEquals("Bearer test-access", presign.headers[HttpHeaders.Authorization])
            val put = uploads.single()
            assertEquals(HttpMethod.Put, put.method)
            assertNull(put.headers[HttpHeaders.Authorization])
            assertEquals(SIGNED_HEADER_VALUE, put.headers[SIGNED_HEADER_NAME])
            assertEquals(PhotoMimeType.JPEG, put.body.contentType.toString())
            assertEquals(UPLOAD_URL, put.url.toString())
            assertArrayEquals(PHOTO_CONTENT.toByteArray(), bytes(put))
        }

    @Test
    fun invalidReservationsNeverUpload() =
        runTest {
            val invalid =
                listOf(
                    RESERVATION.replace("https://uploads.test", "http://uploads.test"),
                    RESERVATION.replace(IMAGE_EXPIRES_AT, NOW),
                    RESERVATION.replace(RESERVATION_EXPIRES_AT, NOW),
                    RESERVATION.replace(PHOTO_REFERENCE, ""),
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
            mock(CREATED_RESPONSE, HttpStatusCode.Created) { requests += it }.use { api ->
                assertEquals(CREATED_ID, source(api).create(draft().toRequest()))
                source(api).create(draft().copy(startsTime = STARTS_TIME).toRequest())
            }
            assertEquals(HttpMethod.Post, requests[0].method)
            assertEquals(COLLECTION_PATH, requests[0].url.encodedPath)
            assertEquals(Json.parseToJsonElement(EXPECTED_CREATE_REQUEST), json(requests[0]))
            val startsTime = json(requests[1])[STARTS_TIME_FIELD]?.jsonPrimitive?.content
            assertEquals(STARTS_TIME.toString(), startsTime)
        }

    @Test
    fun ambiguousCreateResponseDoesNotResubmit() =
        runTest {
            val cases = listOf("{}", """{"id":0}""", NETWORK_FAILURE_CASE, UNEXPECTED_STATUS_CASE)
            for (body in cases) {
                var calls = 0
                apiTestClient(
                    MockEngine {
                        calls++
                        if (body == NETWORK_FAILURE_CASE) throw IOException()
                        val status =
                            if (body == UNEXPECTED_STATUS_CASE) {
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
            for (operation in listOf(READ_OPERATION, CREATE_OPERATION, UPLOAD_OPERATION)) {
                apiTestClient(
                    MockEngine {
                        if (operation != UPLOAD_OPERATION) throw CancellationException()
                        respond(RESERVATION, headers = JSON_HEADERS)
                    },
                ).use { api ->
                    val engine = MockEngine { throw CancellationException() }
                    uploadClient(engine).use { upload ->
                        val source = source(api = api, upload = upload)
                        val bytes = byteArrayOf(1)
                        val result =
                            runCatching {
                                when (operation) {
                                    READ_OPERATION -> source.fetchDetail(IMPROMPTU_ID)
                                    CREATE_OPERATION -> source.create(draft().toRequest())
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
        bytes: ByteArray = PHOTO_CONTENT.toByteArray(),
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
            photo = ImpromptuUploadedPhoto(PHOTO_REFERENCE, Instant.parse(RESERVATION_EXPIRES_AT)),
            startsDate = STARTS_DATE,
            startsTime = null,
            recruitmentDeadline = RECRUITMENT_DEADLINE,
            capacity = CAPACITY,
            openChatUrl = OPEN_CHAT_URL,
        )

    companion object {
        private const val IMPROMPTU_ID = 7L
        private const val CREATED_ID = 9L
        private const val COLLECTION_PATH = "/api/impromptus"
        private const val DETAIL_PATH = "$COLLECTION_PATH/$IMPROMPTU_ID"
        private const val PARTICIPANTS_PATH = "$DETAIL_PATH/participants"
        private const val THUMBNAIL_PATH = "$DETAIL_PATH/thumbnail-image"
        private const val PRESIGN_PATH = "$COLLECTION_PATH/thumbnail-images/presign"
        private const val STARTS_TIME_FIELD = "startsTime"
        private const val CREATED_RESPONSE = """{"id":9}"""
        private const val UNEXPECTED_PATH_MESSAGE = "Unexpected path"
        private const val NETWORK_FAILURE_CASE = "network"
        private const val UNEXPECTED_STATUS_CASE = "unexpected-status"
        private const val READ_OPERATION = "read"
        private const val CREATE_OPERATION = "create"
        private const val UPLOAD_OPERATION = "put"
        private const val MUTATED_PHOTO_CHARACTER = 'z'
        private const val NOW = "2027-01-01T00:00:00Z"
        private const val PHOTO_CONTENT = "abc"
        private const val PHOTO_REFERENCE = "photo-ref"
        private const val RESERVATION_EXPIRES_AT = "2027-01-01T01:00:00Z"
        private const val IMAGE_EXPIRES_AT = "2027-01-01T00:05:00Z"
        private const val IMAGE_URL = "https://images.test/photo?token=a%2Bb"
        private const val UPLOAD_URL = "https://uploads.test/photo?token=a%2Bb"
        private const val SIGNED_HEADER_NAME = "X-Signed"
        private const val SIGNED_HEADER_VALUE = "signed"
        private const val CAPACITY = 2
        private const val OPEN_CHAT_URL = "open.kakao.com/room"
        private val STARTS_DATE = LocalDate.of(2027, 1, 2)
        private val STARTS_TIME = LocalTime.of(18, 30)
        private val RECRUITMENT_DEADLINE = LocalDateTime.of(2027, 1, 1, 23, 0)
        private val JSON_HEADERS =
            headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
        private const val CHECKSUM = "ungWv48Bz+pBQUDeXa4iI7ADYaOWF3qctBD/YfIAFa0="
        private val EXPECTED_PRESIGN_REQUEST =
            """
            {"contentType":"image/jpeg","sizeBytes":3,"checksumSha256":"$CHECKSUM"}
            """.trimIndent()
        private val EXPECTED_CREATE_REQUEST =
            """
            {"title":"title","body":"body","thumbnailReference":"photo-ref",
            "startsDate":"2027-01-02","startsTime":null,"recruitmentDeadlineDate":"2027-01-01",
            "recruitmentDeadlineTime":"23:00","capacity":2,"openChatUrl":"open.kakao.com/room"}
            """.trimIndent()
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
