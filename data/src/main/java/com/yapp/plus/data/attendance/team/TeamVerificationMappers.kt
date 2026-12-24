package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import com.yapp.plus.domain.profile.model.UserPosition
import java.time.Instant

internal fun String?.toVerificationPosition(): UserPosition? = UserPosition.entries.firstOrNull { it.name == this }

internal fun verificationPhotoImage(
    url: String?,
    expiresAt: String?,
): TeamAttendancePhotoImage? =
    if (url.isNullOrBlank() || expiresAt == null) null else TeamAttendancePhotoImage(url, Instant.parse(expiresAt))
