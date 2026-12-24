package com.yapp.plus.data.attendance.team

import com.yapp.plus.data.apiTestClient
import com.yapp.plus.domain.attendance.model.TeamVerificationFailure
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.result.YappResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TeamVerificationsApiTest {
    @Test
    fun fetchProgressUsesServerCountsAndUploaderPosition() =
        runTest {
            val engine =
                MockEngine { request ->
                    assertEquals(HttpMethod.Get, request.method)
                    assertEquals("/api/sessions/current-week/team-attendance-photos", request.url.encodedPath)
                    respond(
                        """{"sessionId":72,"sessionName":"7주차 팀 세션","approvedTeamCount":1,"totalTeamCount":2,"teams":[{"teamId":9,"teamName":"Web 1팀","approved":true,"uploaderPosition":"WEB"},{"teamId":10,"teamName":"App 1팀","approved":false,"uploaderPosition":null}]}""",
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            apiTestClient(engine).use { client ->
                val repo = TeamVerificationsRepositoryImpl(TeamVerificationsRemoteDataSource(client))
                val result = repo.fetchCurrentWeekProgress() as YappResult.Success
                val progress = checkNotNull(result.value)
                assertEquals(1, progress.approvedTeamCount)
                assertEquals(2, progress.totalTeamCount)
                assertEquals(UserPosition.WEB, progress.teams.first().uploaderPosition)
                assertNull(progress.teams.last().uploaderPosition)
            }
        }

    @Test
    fun fetchSessionsAndFeedUseDistinctPathsAndRetainExpiredPhotoMetadata() =
        runTest {
            val engine =
                MockEngine { request ->
                    val json =
                        when (request.url.encodedPath) {
                            "/api/generations/29/team-attendance-photos" ->
                                """{"sessions":[{"sessionId":72,"title":"7주차 팀 세션","startsAt":"2026-12-20T02:00:00Z","photos":[{"photoId":1,"teamId":9,"teamName":"Web 1팀","approvedAt":null,"imageUrl":null,"imageUrlExpiresAt":null}]}]}"""
                            "/api/sessions/72/team-attendance-photos/feed" ->
                                """{"sessionId":72,"sessionTitle":"7주차 팀 세션","items":[{"photoId":1,"teamId":9,"teamName":"Web 1팀","uploader":null,"uploadedAt":"2026-12-20T03:00:00Z","uploadedTime":"12.20 12:00","attendedCount":2,"teamMemberCount":3,"imageUrl":null,"imageUrlExpiresAt":null}]}"""
                            else -> error("Unexpected request")
                        }
                    respond(json, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                }
            apiTestClient(engine).use { client ->
                val repo = TeamVerificationsRepositoryImpl(TeamVerificationsRemoteDataSource(client))
                val sessions = (repo.fetchSessions(29) as YappResult.Success).value
                assertEquals(72L, sessions.single().sessionId)
                assertNull(
                    sessions
                        .single()
                        .photos
                        .single()
                        .image,
                )
                val post = (repo.fetchFeed(72) as YappResult.Success).value.items.single()
                assertEquals(2, post.attendedCount)
                assertEquals(3, post.teamMemberCount)
                assertNull(post.uploaderName)
                assertNull(post.image)
            }
        }

    @Test
    fun absenceOfCurrentWeekIsNotFailureAndPermissionDenialIsNotEmpty() =
        runTest {
            val engine =
                MockEngine { request ->
                    val status =
                        if (request.url.encodedPath.contains("current-week")) {
                            HttpStatusCode.NotFound
                        } else {
                            HttpStatusCode.Forbidden
                        }
                    respond("{}", status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                }
            apiTestClient(engine).use { client ->
                val repo = TeamVerificationsRepositoryImpl(TeamVerificationsRemoteDataSource(client))
                assertEquals(YappResult.Success(null), repo.fetchCurrentWeekProgress())
                assertEquals(YappResult.Failure(TeamVerificationFailure.NOT_ELIGIBLE), repo.fetchFeed(72))
            }
        }
}
