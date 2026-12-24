package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamVerificationThumbnail
import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationThumbnailResponse(
    val photoId: Long,
    val teamId: Long,
    val teamName: String,
    val imageUrl: String?,
    val imageUrlExpiresAt: String?,
) {
    fun toDomain(): TeamVerificationThumbnail =
        TeamVerificationThumbnail(photoId, teamId, teamName, verificationPhotoImage(imageUrl, imageUrlExpiresAt))
}
