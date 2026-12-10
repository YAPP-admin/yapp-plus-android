package com.yapp.plus.domain.session.repository

import com.yapp.plus.domain.attendance.model.AttendanceLocationFailure
import com.yapp.plus.domain.attendance.model.AttendanceLocationReading
import com.yapp.plus.domain.session.model.SessionCoordinates
import com.yapp.plus.domain.session.model.SessionDistance

fun interface SessionDistanceRepository {
    suspend fun fetchDistanceTo(coordinates: SessionCoordinates): SessionDistance

    suspend fun fetchPreciseDistanceTo(coordinates: SessionCoordinates): AttendanceLocationReading =
        AttendanceLocationReading.Failed(AttendanceLocationFailure.UNAVAILABLE)
}
