package com.yapp.plus.data.session

import com.yapp.plus.domain.attendance.model.AttendanceLocationReading
import com.yapp.plus.domain.session.model.SessionCoordinates
import com.yapp.plus.domain.session.model.SessionDistance

interface SessionDistanceDataSource {
    suspend fun fetchDistanceTo(coordinates: SessionCoordinates): SessionDistance

    suspend fun fetchPreciseDistanceTo(coordinates: SessionCoordinates): AttendanceLocationReading
}
