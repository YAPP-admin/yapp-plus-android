package com.yapp.plus.domain.impromptu.model

import java.time.Instant

data class ImpromptuThumbnailImage(
    val url: String,
    val expiresAt: Instant,
)
