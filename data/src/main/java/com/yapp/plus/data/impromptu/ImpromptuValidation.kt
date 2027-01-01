package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.net.URI

internal fun isSecureImpromptuUrl(value: String): Boolean =
    runCatching {
        val uri = URI(value)
        uri.scheme == "https" &&
            !uri.host.isNullOrBlank() &&
            uri.rawUserInfo == null &&
            uri.fragment == null
    }.getOrDefault(false)

internal fun ImpromptuDraft.toRequest() =
    buildJsonObject {
        put("title", title)
        put("body", body)
        put("thumbnailReference", photo.reference)
        put("startsDate", startsDate.toString())
        put("startsTime", startsTime?.toString())
        put("recruitmentDeadlineDate", recruitmentDeadline.toLocalDate().toString())
        put("recruitmentDeadlineTime", recruitmentDeadline.toLocalTime().toString())
        put("capacity", capacity)
        put("openChatUrl", openChatUrl?.takeUnless { it.isBlank() })
    }
