package com.yapp.plus.domain.attendance.model

sealed interface AttendanceLocationReading {
    data class Measured(
        val meters: Float,
        val accuracyMeters: Float?,
    ) : AttendanceLocationReading

    data class Failed(
        val reason: AttendanceLocationFailure,
    ) : AttendanceLocationReading
}
