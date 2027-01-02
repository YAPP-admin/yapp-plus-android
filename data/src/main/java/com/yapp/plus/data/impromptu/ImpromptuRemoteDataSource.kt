package com.yapp.plus.data.impromptu

import com.yapp.plus.data.network.UPLOAD_CHECKSUM_ALGORITHM
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.util.encodeBase64
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.security.MessageDigest
import java.time.Clock
import java.time.Instant

internal class ImpromptuRemoteDataSource(
    private val client: HttpClient,
    private val uploadClient: HttpClient,
    private val clock: Clock = Clock.systemUTC(),
) : ImpromptuDataSource {
    override suspend fun fetchDetail(id: Long): ImpromptuDetailResponse {
        val response = client.get(ImpromptuApi.detailPath(id))
        return response.body()
    }

    override suspend fun fetchParticipants(id: Long): ImpromptuParticipantsResponse =
        client.get(ImpromptuApi.participantsPath(id)).body()

    override suspend fun fetchThumbnail(id: Long): ImpromptuImageResponse =
        client.get(ImpromptuApi.thumbnailPath(id)).body()

    override suspend fun create(request: JsonObject): Long {
        val response =
            client.post(ImpromptuApi.COLLECTION_PATH) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        check(response.status == HttpStatusCode.Created)
        val id = response.body<ImpromptuCreatedResponse>().id
        require(id >= ImpromptuApi.MIN_ID)
        return id
    }

    override suspend fun edit(
        id: Long,
        request: JsonObject,
    ) {
        val response =
            client.put(ImpromptuApi.detailPath(id)) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        check(response.status == HttpStatusCode.NoContent)
    }

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): ImpromptuPhotoReservation {
        val payload = bytes.copyOf()
        val reservation =
            client
                .post(ImpromptuApi.THUMBNAIL_PRESIGN_PATH) {
                    contentType(ContentType.Application.Json)
                    setBody(photoRequest(contentType, payload))
                }.body<ImpromptuPhotoReservation>()
        validateReservation(reservation)
        upload(reservation, payload)
        return reservation
    }

    private fun photoRequest(
        contentType: String,
        bytes: ByteArray,
    ) = buildJsonObject {
        val checksum = MessageDigest.getInstance(UPLOAD_CHECKSUM_ALGORITHM).digest(bytes)
        put(ImpromptuApi.CONTENT_TYPE_FIELD, contentType)
        put(ImpromptuApi.SIZE_BYTES_FIELD, bytes.size)
        put(ImpromptuApi.CHECKSUM_SHA256_FIELD, checksum.encodeBase64())
    }

    private fun validateReservation(reservation: ImpromptuPhotoReservation) {
        val now = clock.instant()
        require(reservation.reference.isNotBlank() && isSecureImpromptuUrl(reservation.uploadUrl))
        require(Instant.parse(reservation.uploadExpiresAt).isAfter(now))
        require(Instant.parse(reservation.reservationExpiresAt).isAfter(now))
    }

    private suspend fun upload(
        reservation: ImpromptuPhotoReservation,
        bytes: ByteArray,
    ) {
        try {
            val response =
                uploadClient.put(reservation.uploadUrl) {
                    for ((name, value) in reservation.uploadHeaders) headers.append(name, value)
                    setBody(bytes)
                }
            check(response.status.isSuccess())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            throw ImpromptuUploadException(exception)
        }
    }
}
