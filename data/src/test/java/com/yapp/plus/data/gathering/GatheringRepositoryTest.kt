package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringFilter
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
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
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class GatheringRepositoryTest {
    @Test fun mapsPublishedListAndPreservesCursorAndUnknownImageReference() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            val repository = repository(LIST) { requests += it }
            val result =
                repository.fetchGatherings(
                    GatheringFilter.GATHERING,
                    "a+b/=",
                ) as YappResult.Success
            assertEquals("next", result.value.nextCursor)
            assertNull(
                result.value.items
                    .single()
                    .thumbnailUrl,
            )
            assertEquals("GATHERING", requests.single().url.parameters["filter"])
            assertEquals("a+b/=", requests.single().url.parameters["cursor"])
        }

    @Test fun preservesNullAuthorAndDoesNotInventPreviewUrls() =
        runTest {
            val repository = repository(ACTIVITY)
            val activity = (repository.fetchActivity(1) as YappResult.Success).value
            assertTrue(activity.canWrite)
            assertTrue(activity.weeks.single().isCompleted)
            assertNull(activity.posts.single().authorName)
            assertEquals(2, activity.posts.single().photoCount)
            assertTrue(
                activity.posts
                    .single()
                    .photoUrls
                    .isEmpty(),
            )
        }

    @Test fun detailKeepsPhotoOrderAndNullableBody() =
        runTest {
            val result = repository(DETAIL).fetchPost(1, 7) as YappResult.Success
            assertEquals(
                listOf(
                    "https://images.test/1",
                    "https://images.test/2",
                ),
                result.value.photoUrls,
            )
            assertNull(result.value.body)
        }

    @Test fun rejectsMismatchedPostAndUnsafePhotoUrl() =
        runTest {
            assertEquals(
                YappResult.Failure(GatheringFailure.Unavailable),
                repository(DETAIL).fetchPost(
                    1,
                    8,
                ),
            )
            assertEquals(
                YappResult.Failure(GatheringFailure.Unavailable),
                repository(
                    DETAIL.replace(
                        "https://images.test/1",
                        "http://images.test/1",
                    ),
                ).fetchPost(
                    1,
                    7,
                ),
            )
        }

    @Test fun mapsParticipantsWithoutInventingUnknownPosition() =
        runTest {
            val result = repository(PARTICIPANTS).fetchParticipants(1) as YappResult.Success
            assertTrue(
                result.value.participants
                    .single()
                    .isLeader,
            )
            assertNull(
                result.value.participants
                    .single()
                    .position,
            )
        }

    @Test fun commentsKeepEditedAndDeletedAuthor() =
        runTest {
            val result = repository(COMMENTS).fetchComments(1, 7) as YappResult.Success
            assertTrue(
                result.value.items
                    .single()
                    .isEdited,
            )
            assertNull(
                result.value.items
                    .single()
                    .authorId,
            )
        }

    @Test fun likeUsesPutAndDeleteAndReturnsServerCount() =
        runTest {
            val requests = mutableListOf<HttpRequestData>()
            val repository =
                repository(
                    """
{
  "likedByMe": true,
  "likeCount": 4
}
""",
                ) { requests += it }
            assertEquals(
                4L,
                (
                    repository.changeLike(
                        1,
                        7,
                        true,
                    ) as YappResult.Success
                ).value.likeCount,
            )
            repository.changeLike(1, 7, false)
            assertEquals(listOf(HttpMethod.Put, HttpMethod.Delete), requests.map { it.method })
            assertTrue(requests.all { it.url.encodedPath == "/api/gatherings/1/posts/7/likes/me" })
        }

    @Test fun deleteRequiresNoContent() =
        runTest {
            assertEquals(
                YappResult.Success(Unit),
                repository(
                    "",
                    HttpStatusCode.NoContent,
                ).deletePost(
                    1,
                    7,
                ),
            )
            assertEquals(
                YappResult.Failure(GatheringFailure.Unavailable),
                repository(
                    "{}",
                    HttpStatusCode.OK,
                ).deletePost(
                    1,
                    7,
                ),
            )
        }

    @Test fun mapsAuthorizationMissingAndConflictByOperation() =
        runTest {
            assertEquals(
                YappResult.Failure(GatheringFailure.Forbidden),
                repository(
                    "{}",
                    HttpStatusCode.Forbidden,
                ).fetchPost(
                    1,
                    7,
                ),
            )
            assertEquals(
                YappResult.Failure(GatheringFailure.NotFound),
                repository(
                    "{}",
                    HttpStatusCode.NotFound,
                ).fetchPost(
                    1,
                    7,
                ),
            )
            assertEquals(
                YappResult.Failure(GatheringFailure.NotStarted),
                repository(
                    "{}",
                    HttpStatusCode.Conflict,
                ).fetchActivity(1),
            )
            assertEquals(
                YappResult.Failure(GatheringFailure.Closed),
                repository(
                    "{}",
                    HttpStatusCode.Conflict,
                ).deletePost(
                    1,
                    7,
                ),
            )
        }

    @Test fun missingRequiredNullableFieldIsFailure() =
        runTest {
            assertEquals(
                YappResult.Failure(GatheringFailure.Unavailable),
                repository(DETAIL.replace("\"body\": null,", "")).fetchPost(1, 7),
            )
        }

    @Test fun cancellationPropagates() =
        runTest {
            val client = HttpClient(MockEngine { throw CancellationException("cancel") })
            try {
                GatheringRepositoryImpl(GatheringRemoteDataSource(client)).fetchPost(1, 7)
                fail("Cancellation must propagate")
            } catch (_: CancellationException) {
            } finally {
                client.close()
            }
        }

    private fun repository(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        onRequest: (HttpRequestData) -> Unit = {},
    ): GatheringRepositoryImpl {
        val client =
            HttpClient(
                MockEngine { request ->
                    onRequest(request)
                    respond(
                        body,
                        status,
                        headersOf(
                            HttpHeaders.ContentType,
                            "application/json",
                        ),
                    )
                },
            ) {
                expectSuccess = true
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                defaultRequest { url("https://api.test/api/") }
            }
        return GatheringRepositoryImpl(GatheringRemoteDataSource(client))
    }

    companion object {
        val POST = """
{
  "id": 7,
  "week": 2,
  "createdAt": "2026-12-21T01:00:00Z",
  "authorId": 3,
  "authorName": null,
  "body": null,
  "photoPreviewReferences": [
    "object/1"
  ],
  "photoCount": 2,
  "likeCount": 4,
  "commentCount": 1,
  "likedByMe": false
}
"""
        val ACTIVITY = """
{
  "weeks": [
    {
      "week": 2,
      "completed": true
    }
  ],
  "canWrite": true,
  "items": [$POST],
  "nextCursor": null
}
"""
        val DETAIL = """
{
  "id": 7,
  "week": 2,
  "createdAt": "2026-12-21T01:00:00Z",
  "authorId": 3,
  "authorName": "작성자",
  "authorProfileImageUrl": null,
  "body": null,
  "photoUrls": [
    "https://images.test/1",
    "https://images.test/2"
  ],
  "photoReferences": [
    "one",
    "two"
  ],
  "likeCount": 4,
  "commentCount": 1,
  "likedByMe": false
}
"""
        val LIST = """
{
  "items": [
    {
      "id": 1,
      "type": "GATHERING",
      "title": "모임",
      "subtitle": "소개",
      "thumbnailReference": "object/reference",
      "recruitmentStatus": "CLOSED",
      "recruitmentClosesAt": "2026-12-20T00:00:00Z",
      "participantCount": 2,
      "capacity": 4
    }
  ],
  "nextCursor": "next"
}
"""
        val PARTICIPANTS = """
{
  "id": 1,
  "title": "모임",
  "subtitle": "소개",
  "thumbnailReference": "object/reference",
  "participantCount": 1,
  "capacity": 4,
  "participants": [
    {
      "name": "이름",
      "role": "LEADER",
      "generationNumber": null,
      "position": "FUTURE"
    }
  ]
}
"""
        val COMMENTS = """
{
  "items": [
    {
      "id": 2,
      "authorId": null,
      "authorName": "탈퇴 사용자",
      "authorProfileImageUrl": null,
      "body": "댓글",
      "createdAt": "2026-12-20T00:00:00Z",
      "edited": true,
      "editedAt": "2026-12-21T00:00:00Z",
      "canEdit": false,
      "canDelete": false
    }
  ],
  "nextCursor": null
}
"""
    }
}
