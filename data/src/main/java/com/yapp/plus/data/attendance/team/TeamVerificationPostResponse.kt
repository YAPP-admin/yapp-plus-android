package com.yapp.plus.data.attendance.team

import com.yapp.plus.domain.attendance.model.TeamVerificationPost
import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationPostResponse(
    val photoId: Long,
    val teamId: Long,
    val teamName: String,
    val uploader: TeamVerificationUploaderResponse?,
    val uploadedTime: String,
    val attendedCount: Int,
    val teamMemberCount: Int,
    val imageUrl: String?,
    val imageUrlExpiresAt: String?,
) {
    fun toDomain(): TeamVerificationPost =
        TeamVerificationPost(
            photoId,
            teamId,
            teamName,
            uploader?.name,
            uploader?.position.toVerificationPosition(),
            uploadedTime,
            attendedCount,
            teamMemberCount,
            verificationPhotoImage(imageUrl, imageUrlExpiresAt),
        )
}
