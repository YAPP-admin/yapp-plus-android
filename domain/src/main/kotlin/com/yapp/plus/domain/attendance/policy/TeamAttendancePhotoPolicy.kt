package com.yapp.plus.domain.attendance.policy

import com.yapp.plus.domain.media.PhotoMimeType

object TeamAttendancePhotoPolicy {
    const val MAX_PHOTO_BYTES = 10 * 1024 * 1024

    fun supportsMimeType(value: String?): Boolean = value == PhotoMimeType.JPEG || value == PhotoMimeType.PNG
}
