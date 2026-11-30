package com.yapp.plus.data.attendance

import kotlinx.serialization.Serializable

@Serializable
internal data class SaveAttendanceReportRequest(
    val types: List<String>,
    val reason: String,
)
