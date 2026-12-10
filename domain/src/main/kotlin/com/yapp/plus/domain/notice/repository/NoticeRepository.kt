package com.yapp.plus.domain.notice.repository

import com.yapp.plus.domain.notice.model.NoticeDetail
import com.yapp.plus.domain.notice.model.NoticePage
import com.yapp.plus.domain.notice.model.NoticeType

interface NoticeRepository {
    suspend fun fetchNotices(
        type: NoticeType? = null,
        cursor: String? = null,
    ): NoticePage

    suspend fun fetchNotice(id: Long): NoticeDetail

    suspend fun markRead(id: Long)
}
