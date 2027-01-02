package com.yapp.plus.data.impromptu

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.impromptu.model.ImpromptuEditDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditFailure
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ImpromptuEditRepositoryTest {
    private val original = ImpromptuTestFixtures.DETAIL.toDomain()
    private val draft =
        ImpromptuTestFixtures.DRAFT.let {
            ImpromptuEditDraft(
                it.title,
                it.body,
                it.photo,
                it.startsDate,
                it.startsTime,
                it.recruitmentDeadline,
                it.capacity,
                it.openChatUrl,
            )
        }
    private val clock = ImpromptuTestFixtures.CLOCK

    @Test fun putUsesVerifiedReplacementReferenceAndExplicitNulls() =
        runTest {
            var count = 0
            val engine =
                MockEngine { request ->
                    count++
                    assertEquals(HttpMethod.Put, request.method)
                    assertEquals("/api/impromptus/7", request.url.encodedPath)
                    val json =
                        Json
                            .parseToJsonElement(
                                (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString(),
                            ).jsonObject
                    assertEquals("photo-ref", json["thumbnailReference"]?.jsonPrimitive?.content)
                    assertEquals(JsonNull, json["startsTime"])
                    assertEquals(JsonNull, json["openChatUrl"])
                    respond("", HttpStatusCode.NoContent)
                }
            apiTestClient(engine).use { client ->
                val repo = ImpromptuEditRepositoryImpl(ImpromptuRemoteDataSource(client, client, clock), clock)
                assertEquals(YappResult.Success(Unit), repo.editImpromptu(original, draft))
                assertEquals(1, count)
            }
        }

    @Test fun putOmitsThumbnailReferenceWhenKeepingExistingPhoto() =
        runTest {
            var count = 0
            val engine =
                MockEngine { request ->
                    count++
                    assertEquals(HttpMethod.Put, request.method)
                    assertEquals("/api/impromptus/7", request.url.encodedPath)
                    val json =
                        Json
                            .parseToJsonElement(
                                (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString(),
                            ).jsonObject
                    assertFalse(json.containsKey("thumbnailReference"))
                    assertEquals(JsonNull, json["startsTime"])
                    assertEquals(JsonNull, json["openChatUrl"])
                    respond("", HttpStatusCode.NoContent)
                }
            apiTestClient(engine).use { client ->
                val repo = ImpromptuEditRepositoryImpl(ImpromptuRemoteDataSource(client, client, clock), clock)
                assertEquals(YappResult.Success(Unit), repo.editImpromptu(original, draft.copy(photo = null)))
                assertEquals(1, count)
            }
        }

    @Test fun explicitConflictAndRejectionAreMappedWithoutRetry() =
        runTest {
            for ((status, expected) in listOf(
                HttpStatusCode.Conflict to ImpromptuEditFailure.Conflict,
                HttpStatusCode.Forbidden to ImpromptuEditFailure.Forbidden,
                HttpStatusCode.ServiceUnavailable to ImpromptuEditFailure.Unconfirmed,
                HttpStatusCode.BadRequest to ImpromptuEditFailure.InvalidInput,
            )) {
                var count = 0
                apiTestClient(
                    MockEngine {
                        count++
                        respond("{}", status, headersOf(HttpHeaders.ContentType, "application/json"))
                    },
                ).use { client ->
                    val repo = ImpromptuEditRepositoryImpl(ImpromptuRemoteDataSource(client, client, clock), clock)
                    assertEquals(YappResult.Failure(expected), repo.editImpromptu(original, draft))
                    assertEquals(1, count)
                }
            }
        }

    @Test fun expiredPhotoAndLockedScheduleNeverReachServerAndTransportErrorIsUnconfirmed() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repo = ImpromptuEditRepositoryImpl(source, clock)
            assertEquals(
                YappResult.Failure(ImpromptuEditFailure.InvalidPhoto),
                repo.editImpromptu(
                    original,
                    draft.copy(photo = requireNotNull(draft.photo).copy(reservationExpiresAt = clock.instant())),
                ),
            )
            assertEquals(
                YappResult.Failure(ImpromptuEditFailure.InvalidInput),
                repo.editImpromptu(
                    original.copy(card = original.card.copy(isRecruiting = false)),
                    draft,
                ),
            )
            assertEquals(
                YappResult.Failure(ImpromptuEditFailure.InvalidPhoto),
                repo.editImpromptu(original, draft.copy(photo = requireNotNull(draft.photo).copy(reference = " "))),
            )
            assertTrue(source.editRequests.isEmpty())
            source.failure = IOException("lost response")
            assertEquals(YappResult.Failure(ImpromptuEditFailure.Unconfirmed), repo.editImpromptu(original, draft))
            assertEquals(1, source.editRequests.size)
        }
}
