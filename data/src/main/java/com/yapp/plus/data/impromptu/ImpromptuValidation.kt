package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.net.URI

internal fun isSecureImpromptuUrl(value: String): Boolean =
    runCatching {
        val uri = URI(value)
        uri.scheme == ImpromptuApi.HTTPS_SCHEME &&
            !uri.host.isNullOrBlank() &&
            uri.rawUserInfo == null &&
            uri.fragment == null
    }.getOrDefault(false)

internal fun ImpromptuDraft.toRequest() =
    buildJsonObject {
        val deadlineDate = recruitmentDeadline.toLocalDate().toString()
        val deadlineTime = recruitmentDeadline.toLocalTime().toString()
        put(ImpromptuApi.TITLE_FIELD, title)
        put(ImpromptuApi.BODY_FIELD, body)
        put(ImpromptuApi.THUMBNAIL_REFERENCE_FIELD, photo.reference)
        put(ImpromptuApi.STARTS_DATE_FIELD, startsDate.toString())
        put(ImpromptuApi.STARTS_TIME_FIELD, startsTime?.toString())
        put(ImpromptuApi.RECRUITMENT_DEADLINE_DATE_FIELD, deadlineDate)
        put(ImpromptuApi.RECRUITMENT_DEADLINE_TIME_FIELD, deadlineTime)
        put(ImpromptuApi.CAPACITY_FIELD, capacity)
        put(ImpromptuApi.OPEN_CHAT_URL_FIELD, openChatUrl?.takeUnless { it.isBlank() })
    }
