package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.gathering.model.GatheringType
import com.yapp.plus.domain.gathering.model.ImpromptuCard
import com.yapp.plus.domain.gathering.repository.GatheringListRepository
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class GatheringListRepositoryTest {
    @Test fun mixedListPreservesOrderCursorAndSameIdAcrossTypes() =
        runTest {
            client(page(IMPROMPTU, GATHERING)).use { client ->
                val result = repository(client).fetchList(GatheringFilter.ALL) as YappResult.Success
                val items = result.value.items
                assertEquals(
                    listOf(GatheringType.IMPROMPTU, GatheringType.GATHERING),
                    items.map { it.type },
                )
                assertEquals(listOf(1L, 1L), items.map { it.id })
                assertNotEquals(items[0].key, items[1].key)
                assertEquals("next+page/=", result.value.nextCursor)
                assertEquals("소개", (items[1] as GatheringCard).subtitle)
                val impromptu = items[0] as ImpromptuCard
                assertEquals(LocalDate.of(2027, 1, 2), impromptu.startsDate)
                assertEquals(LocalTime.of(18, 30), impromptu.startsTime)
                assertEquals("번개 내용", impromptu.body)
                assertEquals("https://images.test/flash?signature=one", impromptu.thumbnailUrl)
            }
        }

    @Test fun filtersUsePublishedValuesAndPreserveOpaqueCursor() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            client("""{"items":[],"nextCursor":null}""") { requests += it }.use { client ->
                val repository = repository(client)
                for (filter in GatheringFilter.entries) {
                    val result = repository.fetchList(filter, "a+b/=") as YappResult.Success
                    assertTrue(result.value.items.isEmpty())
                    assertNull(result.value.nextCursor)
                }
            }
            assertEquals(
                listOf("ALL", "GATHERING", "IMPROMPTU"),
                requests.map { it.url.parameters["filter"] },
            )
            assertTrue(requests.all { it.url.encodedPath == "/api/gatherings" })
            assertTrue(requests.all { it.url.parameters["cursor"] == "a+b/=" })
        }

    @Test fun nullableGatheringCapacityWorksInMixedAndExistingRepositories() =
        runTest {
            client(page(GATHERING)).use { client ->
                val result =
                    repository(client).fetchList(GatheringFilter.GATHERING) as YappResult.Success
                assertNull((result.value.items.single() as GatheringCard).capacity)
                val existing = GatheringRepositoryImpl(GatheringRemoteDataSource(client))
                val legacy =
                    existing.fetchGatherings(GatheringFilter.GATHERING) as YappResult.Success
                val card = legacy.value.items.single()
                assertNull(card.capacity)
                assertEquals(4, card.participantCount)
            }
        }

    @Test fun overCapacityAndUndecidedTimePreserveServerRecruitmentStatus() =
        runTest {
            val recruiting = IMPROMPTU.replace("\"18:30\"", "null")
            val closed = IMPROMPTU.replace("RECRUITING", "CLOSED")
            val maximumCapacity = closed.replace("\"capacity\": 2", "\"capacity\": 30")
            client(page(recruiting, maximumCapacity)).use { client ->
                val result =
                    repository(client).fetchList(GatheringFilter.FLASH) as YappResult.Success
                val cards = result.value.items.map { it as ImpromptuCard }
                assertEquals(listOf(31, 31), cards.map { it.participantCount })
                assertEquals(listOf(2, 30), cards.map { it.capacity })
                assertEquals(LocalDate.of(2027, 1, 2), cards.first().startsDate)
                assertNull(cards.first().startsTime)
                assertTrue(cards.first().isRecruiting)
                assertFalse(cards.last().isRecruiting)
            }
        }

    @Test fun absentAndUnsafePhotosUseFallbackWithoutInventingUrls() =
        runTest {
            val noPhoto = IMPROMPTU.replace("\"https://images.test/flash?signature=one\"", "null")
            val unsafePhoto = IMPROMPTU.replace("https://images.test", "http://images.test")
            client(page(noPhoto, unsafePhoto)).use { client ->
                val result =
                    repository(client).fetchList(GatheringFilter.FLASH) as YappResult.Success
                assertTrue(result.value.items.all { (it as ImpromptuCard).thumbnailUrl == null })
            }
        }

    @Test fun invalidTypeRequiredFieldsAndValuesFailTheWholePage() =
        runTest {
            val invalidCards =
                listOf(
                    IMPROMPTU.replace("IMPROMPTU", "FUTURE"),
                    IMPROMPTU.replace("\"type\": \"IMPROMPTU\",", ""),
                    IMPROMPTU.replace("\"startsTime\": \"18:30\",", ""),
                    IMPROMPTU.replace("\"capacity\": 2", "\"capacity\": null"),
                    IMPROMPTU.replace("\"capacity\": 2", "\"capacity\": 31"),
                    IMPROMPTU.replace("\"participantCount\": 31", "\"participantCount\": -1"),
                    IMPROMPTU.replace("2027-01-02", "2027-02-30"),
                    IMPROMPTU.replace("18:30", "24:00"),
                    IMPROMPTU.replace("RECRUITING", "FUTURE"),
                    GATHERING.replace("\"capacity\": null,", ""),
                )
            for (card in invalidCards) {
                client(page(GATHERING, card)).use { client ->
                    assertEquals(
                        card,
                        YappResult.Failure(GatheringFailure.Unavailable),
                        repository(client).fetchList(GatheringFilter.ALL),
                    )
                }
            }
        }

    @Test fun missingCursorIsNotInterpretedAsLastPage() =
        runTest {
            client("""{"items":[]}""").use { client ->
                assertEquals(
                    YappResult.Failure(GatheringFailure.Unavailable),
                    repository(client).fetchList(GatheringFilter.ALL),
                )
            }
        }

    @Test fun existingRepositoryRejectsImpromptusBeforeGatheringOnlyNavigation() =
        runTest {
            client(page(IMPROMPTU)).use { client ->
                val existing = GatheringRepositoryImpl(GatheringRemoteDataSource(client))
                assertEquals(
                    YappResult.Failure(GatheringFailure.Unavailable),
                    existing.fetchGatherings(GatheringFilter.ALL),
                )
            }
        }

    @Test fun httpFailuresMapToDomainFailures() =
        runTest {
            val failures =
                mapOf(
                    HttpStatusCode.Unauthorized to GatheringFailure.Forbidden,
                    HttpStatusCode.Forbidden to GatheringFailure.Forbidden,
                    HttpStatusCode.NotFound to GatheringFailure.NotFound,
                    HttpStatusCode.ServiceUnavailable to GatheringFailure.Unavailable,
                )
            for ((status, failure) in failures) {
                client("{}", status).use { client ->
                    assertEquals(
                        YappResult.Failure(failure),
                        repository(client).fetchList(GatheringFilter.ALL),
                    )
                }
            }
        }

    @Test fun cancellationPropagates() =
        runTest {
            val cancellation = CancellationException("cancel")
            HttpClient(MockEngine { throw cancellation }).use { client ->
                val result = runCatching { repository(client).fetchList(GatheringFilter.ALL) }
                assertTrue(result.exceptionOrNull() is CancellationException)
            }
        }

    private fun repository(client: HttpClient): GatheringListRepository =
        GatheringListRepositoryImpl(GatheringRemoteDataSource(client))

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

    private fun page(vararg cards: String) =
        """
        {"items":[${cards.joinToString(",")}],"nextCursor":"next+page/="}
        """.trimIndent()

    companion object {
        val GATHERING =
            """
            {
              "type": "GATHERING",
              "id": 1,
              "title": "소모임",
              "subtitle": "소개",
              "thumbnailReference": "",
              "recruitmentStatus": "CLOSED",
              "recruitmentClosesAt": "2026-12-20T00:00:00Z",
              "participantCount": 4,
              "capacity": null,
              "status": "ACTIVE",
              "startDate": "2026-12-01",
              "endDate": "2027-01-31",
              "openChatUrl": null
            }
            """.trimIndent()

        val IMPROMPTU =
            """
            {
              "type": "IMPROMPTU",
              "id": 1,
              "title": "번개",
              "body": "번개 내용",
              "thumbnailUrl": "https://images.test/flash?signature=one",
              "recruitmentStatus": "RECRUITING",
              "startsDate": "2027-01-02",
              "startsTime": "18:30",
              "participantCount": 31,
              "capacity": 2
            }
            """.trimIndent()
    }
}
