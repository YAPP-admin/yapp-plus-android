package com.yapp.plus.feature.community.settlement.model

import com.yapp.plus.domain.media.PhotoMimeType

private const val PNG_FILENAME = "receipt.png"
private const val JPEG_FILENAME = "receipt.jpg"

class SettlementPhotoInput(
    val bytes: ByteArray,
    val contentType: String,
) {
    val filename: String get() = if (contentType == PhotoMimeType.PNG) PNG_FILENAME else JPEG_FILENAME
}
