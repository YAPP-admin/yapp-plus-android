package com.yapp.plus.data.impromptu

import kotlinx.serialization.Serializable

@Serializable
internal data class ImpromptuPhotoReservation(
    val reference: String,
    val uploadUrl: String,
    val uploadHeaders: Map<String, String>,
    val uploadExpiresAt: String,
    val reservationExpiresAt: String,
)
