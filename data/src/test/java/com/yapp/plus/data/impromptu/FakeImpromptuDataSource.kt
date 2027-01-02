package com.yapp.plus.data.impromptu

import kotlinx.serialization.json.JsonObject

internal class FakeImpromptuDataSource : ImpromptuDataSource {
    var failure: Exception? = null
    var detail = ImpromptuTestFixtures.DETAIL
    var participants = ImpromptuTestFixtures.PARTICIPANTS
    var thumbnail = ImpromptuTestFixtures.THUMBNAIL
    var reservation = ImpromptuTestFixtures.RESERVATION
    var createdId = ImpromptuTestFixtures.CREATED_ID
    var calls = 0
        private set
    val requestedIds = mutableListOf<Long>()
    val createRequests = mutableListOf<JsonObject>()
    var uploadedContentType: String? = null
        private set
    var uploadedSize: Int? = null
        private set

    override suspend fun fetchDetail(id: Long): ImpromptuDetailResponse {
        requestedIds += id
        recordCall()
        return detail
    }

    override suspend fun fetchParticipants(id: Long): ImpromptuParticipantsResponse {
        requestedIds += id
        recordCall()
        return participants
    }

    override suspend fun fetchThumbnail(id: Long): ImpromptuImageResponse {
        requestedIds += id
        recordCall()
        return thumbnail
    }

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): ImpromptuPhotoReservation {
        uploadedContentType = contentType
        uploadedSize = bytes.size
        recordCall()
        return reservation
    }

    override suspend fun create(request: JsonObject): Long {
        createRequests += request
        recordCall()
        return createdId
    }

    val editRequests = mutableListOf<Pair<Long, JsonObject>>()

    override suspend fun edit(
        id: Long,
        request: JsonObject,
    ) {
        editRequests += id to request
        recordCall()
    }

    private fun recordCall() {
        calls++
        failure?.let { throw it }
    }
}
