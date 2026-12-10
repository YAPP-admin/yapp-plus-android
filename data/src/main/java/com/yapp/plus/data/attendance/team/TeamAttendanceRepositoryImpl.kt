package com.yapp.plus.data.attendance.team

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.attendance.model.TeamPhotoSubmission
import com.yapp.plus.domain.attendance.policy.TeamAttendancePhotoPolicy
import com.yapp.plus.domain.attendance.repository.TeamAttendanceRepository
import java.time.Instant

class TeamAttendanceRepositoryImpl(
    private val source: TeamPhotoDataSource,
) : TeamAttendanceRepository {
    override suspend fun uploadPhoto(
        sessionId: Long,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ): String {
        require(sessionId > 0 && filename.isNotBlank())
        require(
            TeamAttendancePhotoPolicy.supportsMimeType(contentType) &&
                bytes.size in 1..TeamAttendancePhotoPolicy.MAX_PHOTO_BYTES,
        )
        return invokeRequestOrThrow { source.uploadPhoto(sessionId, filename, contentType, bytes.copyOf()) }
    }

    override suspend fun submitPhoto(
        sessionId: Long,
        imageKey: String,
        membershipIds: Set<Long>,
    ): TeamPhotoSubmission {
        require(
            sessionId > 0 &&
                imageKey.isNotBlank() &&
                membershipIds.isNotEmpty() &&
                membershipIds.all { it > 0 },
        )
        return invokeRequestOrThrow {
            val result = source.submitPhoto(sessionId, imageKey, membershipIds)
            check(result.photoId > 0 && result.status == "PENDING")
            TeamPhotoSubmission(result.photoId, Instant.parse(result.submittedAt))
        }
    }
}
