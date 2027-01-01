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
        val response = client.get("impromptus/$id")
        return response.body()
    }

    override suspend fun fetchParticipants(id: Long): ImpromptuParticipantsResponse =
        client.get("impromptus/$id/participants").body()

    override suspend fun fetchThumbnail(id: Long): ImpromptuImageResponse =
        client.get("impromptus/$id/thumbnail-image").body()

    override suspend fun create(request: JsonObject): Long {
        val response =
            client.post("impromptus") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        check(response.status == HttpStatusCode.Created)
        val id = response.body<ImpromptuCreatedResponse>().id
        require(id > 0)
        return id
    }

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): ImpromptuPhotoReservation {
        val payload = bytes.copyOf()
        val reservation =
            client
                .post("impromptus/thumbnail-images/presign") {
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
        put("contentType", contentType)
        put("sizeBytes", bytes.size)
        put("checksumSha256", checksum.encodeBase64())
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
