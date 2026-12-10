package com.yapp.plus.data.settlement

import com.yapp.plus.domain.settlement.model.SettlementPhoto
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
internal data class SettlementPhotoResponse(
    val imageId: Long,
    val readUrl: String?,
    val expiresAt: String?,
) {
    fun toDomain(): SettlementPhoto =
        SettlementPhoto(imageId, readUrl?.takeIf(::isSecurePhotoUrl), expiresAt?.let(Instant::parse))
}
