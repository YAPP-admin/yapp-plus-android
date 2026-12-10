package com.yapp.plus.domain.attendance.repository

import com.yapp.plus.domain.attendance.model.TeamPhotoSubmission

interface TeamAttendanceRepository {
    suspend fun uploadPhoto(
        sessionId: Long,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ): String

    suspend fun submitPhoto(
        sessionId: Long,
        imageKey: String,
        membershipIds: Set<Long>,
    ): TeamPhotoSubmission
}
