package com.yapp.plus.feature.home

import com.yapp.plus.domain.notice.model.NoticeDetail
import com.yapp.plus.domain.notice.model.NoticePage
import com.yapp.plus.domain.notice.model.NoticeType
import com.yapp.plus.domain.notice.repository.NoticeRepository
import kotlinx.coroutines.CompletableDeferred

internal class FakeHomeNoticeRepository : NoticeRepository {
    var noticeError: Exception? = null
    var requestCount = 0
    var gate: CompletableDeferred<Unit>? = null
    var page = NoticePage(0, emptyList(), null)

    override suspend fun fetchNotices(
        type: NoticeType?,
        cursor: String?,
    ): NoticePage {
        requestCount += 1
        gate?.await()
        noticeError?.let { throw it }
        return page
    }

    override suspend fun fetchNotice(id: Long): NoticeDetail = error("unused")

    override suspend fun markRead(id: Long) = error("unused")
}
