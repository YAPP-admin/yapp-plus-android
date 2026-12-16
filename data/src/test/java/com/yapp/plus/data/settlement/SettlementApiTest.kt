package com.yapp.plus.data.settlement

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.Instant

class SettlementApiTest {
    @Test
    fun requestsAllSettlementsWithoutCursorAndMapsVotingOpen() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    when (request.url.encodedPath) {
                        "/api/afterparties/9/settlements" -> {
                            assertEquals("true", request.url.parameters["all"])
                            assertNull(request.url.parameters["cursor"])
                            respond("""{"items":[],"nextCursor":null}""", headers = jsonHeaders)
                        }
                        "/api/afterparties/9/settlement-participants" ->
                            respond(
                                """{"code":"SETTLEMENT_VOTING_OPEN"}""",
                                status = HttpStatusCode.Conflict,
                                headers = jsonHeaders,
                            )
                        else -> error(request.url.encodedPath)
                    }
                },
            ).use { client ->
                val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                assertTrue(repository.fetchSettlements(9, cursor = null, all = true) is YappResult.Success)
                assertEquals(
                    YappResult.Failure(AfterpartyFailure.SettlementVotingOpen),
                    repository.fetchCandidates(9, null),
                )
            }
        }

    @Test
    fun paymentResponsePreservesTheServerTimestampAndRequestedStatus() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    assertEquals(HttpMethod.Put, request.method)
                    assertEquals(
                        "/api/afterparties/9/settlements/13/payment",
                        request.url.encodedPath,
                    )
                    val body =
                        Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                    val status = body.getValue("paymentStatus").jsonPrimitive.content
                    respond(
                        """{"paymentStatus":"$status","statusChangedAt":"2026-03-21T15:30:00Z"}""",
                        headers = jsonHeaders,
                    )
                },
            ).use { client ->
                val repository =
                    SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                for (status in SettlementPaymentStatus.entries) {
                    val result = repository.updatePayment(9, 13, status) as YappResult.Success
                    assertEquals(status, result.value.paymentStatus)
                    assertEquals(
                        Instant.parse("2026-03-21T15:30:00Z"),
                        result.value.statusChangedAt,
                    )
                }
            }
        }

    @Test
    fun detailTimestampMappingAcceptsUnknownDatesWithoutInventingOne() {
        val json = Json { ignoreUnknownKeys = true }
        val body =
            """
            {"settlementId":13,"afterpartyId":9,"creatorName":"정산자","isMe":false,
             "totalAmount":36000,"perPersonAmount":12000,"bank":"TOSS",
             "accountNumber":"000-000","accountHolder":"정산자","participantCount":3,
             "debtorCount":2,"paidCount":1,"myAmount":12000,"paymentStatus":"PAID",
             "recipientUserIds":[],"photos":[],"revision":0}
            """.trimIndent()
        assertNull(json.decodeFromString<SettlementDetailResponse>(body).toDomain().statusChangedAt)
        val dated = body.dropLast(1) + """, "statusChangedAt":"2026-03-21T15:30:00Z"}"""
        assertEquals(
            Instant.parse("2026-03-21T15:30:00Z"),
            json.decodeFromString<SettlementDetailResponse>(dated).toDomain().statusChangedAt,
        )
        val unknown = body.dropLast(1) + """, "statusChangedAt":null}"""
        val unknownDetail = json.decodeFromString<SettlementDetailResponse>(unknown).toDomain()
        assertNull(unknownDetail.statusChangedAt)
    }

    @Test
    fun loadsFullCandidateRosterWithoutUsingLegacyCursorOrInviteIds() =
        runTest {
            var requests = 0
            apiTestClient(
                MockEngine { request ->
                    requests++
                    assertEquals("/api/afterparties/9/settlement-participants", request.url.encodedPath)
                    assertEquals("13", request.url.parameters["settlementId"])
                    assertNull(request.url.parameters["cursor"])
                    respond(
                        """
                        {"items":[
                            {"recipientId":null,"userId":42,"name":"테스트","teamName":null,"position":"ANDROID"},
                            {"recipientId":5,"userId":43,"name":"테스트2","teamName":null,"position":"FUTURE_POSITION"},
                            {"userId":44,"name":"테스트3","teamName":null,"position":null}
                        ],"nextCursor":null}
                        """.trimIndent(),
                        headers = jsonHeaders,
                    )
                },
            ).use { client ->
                val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                val result = repository.fetchCandidates(9, 13) as YappResult.Success
                assertEquals(listOf(42L, 43L, 44L), result.value.map { it.userId })
                assertEquals(
                    listOf(UserPosition.ANDROID, UserPosition.UNKNOWN, null),
                    result.value.map { it.position },
                )
                assertEquals(1, requests)
            }
        }

    @Test
    fun requestsOneSettlementOrRecipientPageWithTheSuppliedCursor() =
        runTest {
            val receivedCursors = mutableListOf<String?>()
            apiTestClient(
                MockEngine { request ->
                    receivedCursors.add(request.url.parameters["cursor"])
                    when (request.url.encodedPath) {
                        "/api/afterparties/9/settlements" -> {
                            respond("""{"items":[],"nextCursor":"next-page"}""", headers = jsonHeaders)
                        }
                        "/api/afterparties/9/settlements/13/recipients" -> {
                            assertEquals("UNPAID", request.url.parameters["paymentStatus"])
                            respond("""{"items":[],"nextCursor":null}""", headers = jsonHeaders)
                        }
                        else -> error(request.url.encodedPath)
                    }
                },
            ).use { client ->
                val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                val first = repository.fetchSettlements(9) as YappResult.Success
                assertEquals("next-page", first.value.nextCursor)
                assertEquals(listOf<String?>(null), receivedCursors)
                val last = repository.fetchRecipients(9, 13, SettlementPaymentStatus.UNPAID, "opaque+/=")
                assertNull((last as YappResult.Success).value.nextCursor)
                assertEquals(listOf(null, "opaque+/="), receivedCursors)
            }
        }

    @Test
    fun sendsRevisionAndKeepsAccountAndAttachmentOrder() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    assertEquals(HttpMethod.Put, request.method)
                    assertEquals("/api/afterparties/9/settlements/13", request.url.encodedPath)
                    val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                    assertEquals("0001-234", body.getValue("accountNumber").jsonPrimitive.content)
                    assertEquals(
                        listOf("41", "22"),
                        body.getValue("imageIds").jsonArray.map { it.jsonPrimitive.content },
                    )
                    assertEquals("4", body.getValue("expectedRevision").jsonPrimitive.content)
                    assertEquals(
                        "31",
                        body
                            .getValue("recipientUserIds")
                            .jsonArray
                            .single()
                            .jsonPrimitive.content,
                    )
                    assertNull(body["recipientIds"])
                    respond(
                        """{"code":"SETTLEMENT_REVISION_CONFLICT"}""",
                        status = HttpStatusCode.Conflict,
                        headers = jsonHeaders,
                    )
                },
            ).use { client ->
                val draft =
                    SettlementDraft(
                        SettlementAccount(SettlementBank.TOSS, "0001-234", "정산자"),
                        10_000,
                        4_000,
                        setOf(31),
                        listOf(41, 22),
                    )
                val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                assertEquals(
                    YappResult.Failure(AfterpartyFailure.RevisionConflict),
                    repository.updateSettlement(9, 13, 4, draft),
                )
            }
        }

    @Test
    fun distinguishesHttpStatusFallbackFromNetworkAndDecodeFailures() =
        runTest {
            apiTestClient(
                MockEngine { request ->
                    when (request.url.encodedPath.substringAfterLast('/')) {
                        "1" -> respond("not JSON", status = HttpStatusCode.Forbidden, headers = jsonHeaders)
                        "2" -> throw IOException("offline")
                        "3" -> respond("not JSON", headers = jsonHeaders)
                        else -> error("Unexpected path")
                    }
                },
            ).use { client ->
                val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                assertEquals(YappResult.Failure(AfterpartyFailure.Forbidden), repository.fetchSettlement(9, 1))
                assertEquals(YappResult.Failure(AfterpartyFailure.Unavailable), repository.fetchSettlement(9, 2))
                assertEquals(YappResult.Failure(AfterpartyFailure.Unavailable), repository.fetchSettlement(9, 3))
            }
        }

    @Test
    fun propagatesCancellationFromSettlementRequest() =
        runTest {
            apiTestClient(MockEngine { throw CancellationException("cancelled") }).use { client ->
                val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, client))
                val error = runCatching { repository.fetchSettlement(9, 1) }.exceptionOrNull()
                assertTrue(error is CancellationException)
            }
        }

    @Test
    fun sendsSignedUploadWithSeparateClient() =
        runTest {
            val bytes = byteArrayOf(1, 2, 3)
            apiTestClient(
                MockEngine { request ->
                    assertEquals("/api/afterparties/9/settlement-images/presign", request.url.encodedPath)
                    val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                    assertEquals("13", body.getValue("settlementId").jsonPrimitive.content)
                    assertEquals(
                        "A5BYxvLAy0ksUzsKTRTvd8wPeKvMztUofYShogEc+4E=",
                        body.getValue("checksumSha256").jsonPrimitive.content,
                    )
                    respond(
                        """
                        {"imageId":41,"uploadUrl":"https://upload.example.invalid/receipt",
                         "signedHeaders":{"x-signed":"value"},"expiresAt":"2099-01-01T00:00:00Z"}
                        """.trimIndent(),
                        headers = jsonHeaders,
                    )
                },
            ).use { client ->
                HttpClient(
                    MockEngine { request ->
                        assertEquals(HttpMethod.Put, request.method)
                        assertEquals("upload.example.invalid", request.url.host)
                        assertNull(request.headers[HttpHeaders.Authorization])
                        assertEquals("value", request.headers["x-signed"])
                        assertArrayEquals(bytes, (request.body as OutgoingContent.ByteArrayContent).bytes())
                        respond("", status = HttpStatusCode.OK)
                    },
                ).use { upload ->
                    val repository = SettlementRepositoryImpl(SettlementRemoteDataSource(client, upload))
                    assertEquals(
                        YappResult.Success(41L),
                        repository.uploadPhoto(9, 13, "receipt.png", "image/png", bytes),
                    )
                }
            }
        }
}

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
