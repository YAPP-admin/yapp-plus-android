package com.yapp.plus.feature.home.team.verification.model

import android.graphics.Bitmap
import com.yapp.plus.domain.media.PhotoMimeType

private const val PNG_FILENAME = "team-attendance.png"
private const val JPEG_FILENAME = "team-attendance.jpg"

class HomeTeamPhotoInput(
    val bytes: ByteArray,
    val contentType: String,
    val preview: Bitmap?,
) {
    val filename: String
        get() = if (contentType == PhotoMimeType.PNG) PNG_FILENAME else JPEG_FILENAME
}
