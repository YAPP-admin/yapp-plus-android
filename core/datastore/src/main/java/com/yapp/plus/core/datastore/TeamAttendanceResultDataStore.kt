package com.yapp.plus.core.datastore

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import java.io.File

class TeamAttendanceResultDataStore(
    file: File,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
) {
    private val store =
        DataStoreFactory.create(
            serializer = TeamAttendanceResultSerializer,
            corruptionHandler = ReplaceFileCorruptionHandler { emptyMap() },
            scope = scope,
            produceFile = { file },
        )

    suspend fun fetchRecords(userId: Long): Map<Long, String> =
        store.data
            .first()[userId.toString()]
            .orEmpty()
            .mapNotNull { (session, value) ->
                session.toLongOrNull()?.let { it to value }
            }.toMap()

    suspend fun markShown(
        userId: Long,
        sessionId: Long,
        record: String,
    ) {
        store.updateData { records ->
            val account = records[userId.toString()].orEmpty() + (sessionId.toString() to record)
            records + (userId.toString() to account)
        }
    }
}
