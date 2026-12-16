package com.yapp.plus.data.afterparty

import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartySchedule
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import kotlinx.serialization.Serializable
import java.net.URI
import java.time.Instant

@Serializable
internal data class AfterpartyDetailResponse(
    val afterpartyId: Long,
    val title: String,
    val content: String,
    val startsAt: String,
    val startsAtDisplay: String,
    val deadline: String,
    val deadlineDisplay: String,
    val state: AfterpartyState,
    val settlementOpen: Boolean = false,
    val response: AfterpartyResponse,
    val attendingCount: Int?,
    val hyperlink: String? = null,
) {
    fun toDomain(): AfterpartyDetail =
        AfterpartyDetail(
            afterpartyId,
            title,
            content,
            AfterpartySchedule(Instant.parse(startsAt), startsAtDisplay, Instant.parse(deadline), deadlineDisplay),
            state,
            response,
            attendingCount,
            settlementOpen,
            hyperlink?.takeIf(::isWebAfterpartyLink),
        )
}

internal fun isWebAfterpartyLink(value: String): Boolean =
    runCatching {
        val uri = URI.create(value)
        uri.scheme?.lowercase() in setOf("http", "https") && !uri.host.isNullOrBlank() && uri.userInfo == null
    }.getOrDefault(false)
