package com.yapp.plus.data.attendance

import com.yapp.plus.core.datastore.TeamAttendanceResultDataStore
import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKey
import com.yapp.plus.domain.attendance.model.TeamAttendanceResultKind
import com.yapp.plus.domain.attendance.repository.TeamAttendanceResultHistoryRepository

internal class TeamAttendanceResultHistoryRepositoryImpl(
    private val store: TeamAttendanceResultDataStore,
) : TeamAttendanceResultHistoryRepository {
    override suspend fun fetchShown(userId: Long): Map<Long, TeamAttendanceResultKey> =
        store
            .fetchRecords(userId)
            .mapNotNull { (sessionId, record) ->
                val parts = record.split(":")
                val kind = TeamAttendanceResultKind.entries.firstOrNull { it.name == parts.getOrNull(1) }
                val photo = parts.firstOrNull()?.toLongOrNull()
                if (sessionId <= 0 || kind == null || photo == null || photo < 0 || parts.size != 2) {
                    null
                } else {
                    sessionId to TeamAttendanceResultKey(sessionId, photo.takeIf { it > 0 }, kind)
                }
            }.toMap()

    override suspend fun markShown(
        userId: Long,
        result: TeamAttendanceResultKey,
    ) {
        store.markShown(userId, result.sessionId, "${result.photoId ?: 0}:${result.kind.name}")
    }
}
