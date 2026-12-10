package com.yapp.plus.data.notice

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.notice.model.NoticeDetail
import com.yapp.plus.domain.notice.model.NoticePage
import com.yapp.plus.domain.notice.model.NoticeType
import com.yapp.plus.domain.notice.repository.NoticeRepository

class NoticeRepositoryImpl(
    private val source: NoticeDataSource,
) : NoticeRepository {
    override suspend fun fetchNotices(
        type: NoticeType?,
        cursor: String?,
    ): NoticePage = invokeRequestOrThrow { source.fetchNotices(type?.name ?: "ALL", cursor).toDomain() }

    override suspend fun fetchNotice(id: Long): NoticeDetail {
        require(id > 0)
        return invokeRequestOrThrow {
            val detail = source.fetchNotice(id)
            require(detail.postId == id)
            detail.toDomain()
        }
    }

    override suspend fun markRead(id: Long) {
        require(id > 0)
        invokeRequestOrThrow { source.markRead(id) }
    }
}
