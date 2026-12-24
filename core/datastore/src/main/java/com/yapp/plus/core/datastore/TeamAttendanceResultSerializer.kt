package com.yapp.plus.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

internal object TeamAttendanceResultSerializer : Serializer<Map<String, Map<String, String>>> {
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
