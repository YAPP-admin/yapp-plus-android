package com.yapp.plus.data.impromptu

import kotlinx.serialization.json.JsonObject

internal interface ImpromptuDataSource {
    suspend fun fetchDetail(id: Long): ImpromptuDetailResponse

    suspend fun fetchParticipants(id: Long): ImpromptuParticipantsResponse

    suspend fun fetchThumbnail(id: Long): ImpromptuImageResponse

    suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): ImpromptuPhotoReservation

    suspend fun create(request: JsonObject): Long

    suspend fun edit(
        id: Long,
        request: JsonObject,
    )
}
