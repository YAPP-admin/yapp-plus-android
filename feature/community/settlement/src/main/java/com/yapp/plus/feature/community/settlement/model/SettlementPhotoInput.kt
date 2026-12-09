package com.yapp.plus.feature.community.settlement.model

class SettlementPhotoInput(
    val bytes: ByteArray,
    val contentType: String,
) {
    val filename: String get() = if (contentType == "image/png") "receipt.png" else "receipt.jpg"
}
