package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import java.time.Clock
import java.time.Instant

internal class ImpromptuRepositoryImpl(
    private val source: ImpromptuDataSource,
    private val clock: Clock = Clock.systemUTC(),
) : ImpromptuRepository {
    override suspend fun fetchDetail(id: Long) =
        read(id) { source.fetchDetail(id).also { require(it.id == id) }.toDomain() }

    override suspend fun fetchParticipants(id: Long) =
        read(id) {
            val response = source.fetchParticipants(id)
            response.toDomain()
        }

    override suspend fun fetchThumbnailImage(id: Long) =
        read(id) { source.fetchThumbnail(id).toDomain(clock.instant()) }

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): YappResult<ImpromptuUploadedPhoto, ImpromptuFailure> {
        val isValid =
            contentType in PHOTO_TYPES &&
                bytes.size in ImpromptuApi.MIN_PHOTO_BYTES..ImpromptuApi.MAX_PHOTO_BYTES
        if (!isValid) return YappResult.Failure(ImpromptuFailure.InvalidPhoto)
        val result =
            invokeImpromptuRequest {
                val photo = source.uploadThumbnail(contentType, bytes)
                ImpromptuUploadedPhoto(photo.reference, Instant.parse(photo.reservationExpiresAt))
            }
        return if (result is YappResult.Success && !isUsablePhoto(result.value)) {
            YappResult.Failure(ImpromptuFailure.InvalidPhoto)
        } else {
            result
        }
    }

    override suspend fun createImpromptu(draft: ImpromptuDraft) =
        when {
            !isUsablePhoto(draft.photo) -> YappResult.Failure(ImpromptuFailure.InvalidPhoto)
            !draft.hasMinuteTimes() -> YappResult.Failure(ImpromptuFailure.InvalidRequest)
            !ImpromptuCreationRules.isValidInput(
                title = draft.title,
                body = draft.body,
                startsDate = draft.startsDate,
                startsTime = draft.startsTime,
                deadline = draft.recruitmentDeadline,
                capacity = draft.capacity,
                now = clock.instant(),
            ) -> YappResult.Failure(ImpromptuFailure.InvalidRequest)
            else ->
                invokeImpromptuRequest(isCreation = true) {
                    source.create(draft.toRequest()).also { require(it >= ImpromptuApi.MIN_ID) }
                }
        }

    private fun isUsablePhoto(photo: ImpromptuUploadedPhoto): Boolean =
        photo.reference.isNotBlank() && photo.reservationExpiresAt.isAfter(clock.instant())

    private suspend fun <T> read(
        id: Long,
        block: suspend () -> T,
    ): YappResult<T, ImpromptuFailure> =
        if (id < ImpromptuApi.MIN_ID) {
            YappResult.Failure(ImpromptuFailure.InvalidRequest)
        } else {
            invokeImpromptuRequest(block = block)
        }

    private companion object {
        val PHOTO_TYPES = setOf(PhotoMimeType.JPEG, PhotoMimeType.PNG)
    }
}
