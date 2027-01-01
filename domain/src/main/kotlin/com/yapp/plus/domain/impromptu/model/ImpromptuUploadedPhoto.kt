package com.yapp.plus.domain.impromptu.model

import java.time.Instant

data class ImpromptuUploadedPhoto(
    val reference: String,
    val reservationExpiresAt: Instant,
)
