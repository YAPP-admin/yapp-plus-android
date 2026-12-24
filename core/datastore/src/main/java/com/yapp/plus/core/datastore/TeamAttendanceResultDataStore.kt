package com.yapp.plus.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream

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

private object TeamAttendanceResultSerializer : Serializer<Map<String, Map<String, String>>> {
    override val defaultValue: Map<String, Map<String, String>> = emptyMap()

    override suspend fun readFrom(input: InputStream): Map<String, Map<String, String>> =
        try {
            Json.decodeFromString(input.readBytes().decodeToString())
        } catch (error: SerializationException) {
            throw CorruptionException("Invalid team attendance results", error)
        }

    override suspend fun writeTo(
        t: Map<String, Map<String, String>>,
        output: OutputStream,
    ) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}
