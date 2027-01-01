package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuThumbnailImage
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class ImpromptuImageResponse(
    val url: String,
    val expiresAt: String,
) {
    fun toDomain(now: Instant): ImpromptuThumbnailImage {
        val expiry = Instant.parse(expiresAt)
        require(isSecureImpromptuUrl(url) && expiry.isAfter(now))
        return ImpromptuThumbnailImage(url, expiry)
    }
}
