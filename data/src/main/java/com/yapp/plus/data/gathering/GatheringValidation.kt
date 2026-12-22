package com.yapp.plus.data.gathering

import java.net.URI
import java.time.Instant

internal fun String?.imageUrl(): String? =
    this?.takeIf {
        runCatching {
            val uri = URI(it)
            uri.scheme == "https" && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

internal fun validatePost(
    id: Long,
    week: Int,
    createdAt: String,
    likes: Long,
    comments: Long,
) {
    require(id > 0 && week in 1..14 && likes >= 0 && comments >= 0)
    Instant.parse(createdAt)
}

internal fun String?.validatedCursor(): String? {
    require(this == null || (isNotBlank() && length <= 512))
    return this
}
