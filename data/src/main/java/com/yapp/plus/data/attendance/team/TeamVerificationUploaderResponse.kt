package com.yapp.plus.data.attendance.team

import kotlinx.serialization.Serializable

@Serializable
internal data class TeamVerificationUploaderResponse(
    val name: String?,
    val position: String?,
)
