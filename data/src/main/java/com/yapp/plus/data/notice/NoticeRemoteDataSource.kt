package com.yapp.plus.data.notice

import com.yapp.plus.data.network.CURSOR_QUERY_KEY
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.http.HttpStatusCode

private const val POSTS_PATH = "posts"

class NoticeRemoteDataSource(
    private val client: HttpClient,
) : NoticeDataSource {
    override suspend fun fetchNotices(
        type: String,
        cursor: String?,
    ): NoticePageData {
        val response =
            client
                .get(POSTS_PATH) {
                    parameter("type", type)
                    cursor?.let { parameter(CURSOR_QUERY_KEY, it) }
                }.body<NoticePageResponse>()
        return response.toData()
    }

    override suspend fun fetchNotice(id: Long): NoticeDetailData {
        val response = client.get("${POSTS_PATH}/$id").body<NoticeDetailResponse>()
        return response.toData()
    }

    override suspend fun markRead(id: Long) {
        check(client.put("${POSTS_PATH}/$id/read").status == HttpStatusCode.NoContent)
    }
}
