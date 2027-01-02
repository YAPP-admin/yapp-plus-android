package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime

class ImpromptuRepositoryTest {
    @Test
    fun successfulReadsUseRequestedIdAndExposeDomainValues() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            val detail = repository.fetchDetail(ImpromptuTestFixtures.ID) as YappResult.Success
            val participants = repository.fetchParticipants(ImpromptuTestFixtures.ID)
            val image = repository.fetchThumbnailImage(ImpromptuTestFixtures.ID)
            val thumbnail = (image as YappResult.Success).value
            assertEquals(ImpromptuTestFixtures.ID, detail.value.card.id)
            assertEquals(31, (participants as YappResult.Success).value.participantCount)
            assertEquals(ImpromptuTestFixtures.THUMBNAIL.url, thumbnail.url)
            assertEquals(List(3) { ImpromptuTestFixtures.ID }, source.requestedIds)
        }

    @Test
    fun invalidIdsNeverReachSource() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            for (id in listOf(0L, -1L)) {
                assertFailure(ImpromptuFailure.InvalidRequest, repository.fetchDetail(id))
                assertFailure(ImpromptuFailure.InvalidRequest, repository.fetchParticipants(id))
                assertFailure(ImpromptuFailure.InvalidRequest, repository.fetchThumbnailImage(id))
            }
            assertEquals(0, source.calls)
        }

    @Test
    fun invalidReadResponsesBecomeUnavailable() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            source.detail = source.detail.copy(id = ImpromptuTestFixtures.ID + 1)
            val detail = repository.fetchDetail(ImpromptuTestFixtures.ID)
            assertFailure(ImpromptuFailure.Unavailable, detail)
            source.participants = source.participants.copy(participantCount = -1)
            val participants = repository.fetchParticipants(ImpromptuTestFixtures.ID)
            assertFailure(ImpromptuFailure.Unavailable, participants)
            val expiresAt = ImpromptuTestFixtures.NOW.toString()
            source.thumbnail = source.thumbnail.copy(expiresAt = expiresAt)
            val image = repository.fetchThumbnailImage(ImpromptuTestFixtures.ID)
            assertFailure(ImpromptuFailure.Unavailable, image)
        }

    @Test
    fun photoMimeAndSizeBoundsAreValidatedBeforeUpload() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            val invalidType = repository.uploadThumbnail("image/gif", byteArrayOf(1))
            assertFailure(ImpromptuFailure.InvalidPhoto, invalidType)
            for (size in listOf(0, ImpromptuTestFixtures.MAX_PHOTO_BYTES + 1)) {
                val result = repository.uploadThumbnail(PhotoMimeType.JPEG, ByteArray(size))
                assertFailure(ImpromptuFailure.InvalidPhoto, result)
            }
            assertEquals(0, source.calls)
            for (type in listOf(PhotoMimeType.JPEG, PhotoMimeType.PNG)) {
                for (size in listOf(1, ImpromptuTestFixtures.MAX_PHOTO_BYTES)) {
                    val result = repository.uploadThumbnail(type, ByteArray(size))
                    assertEquals(YappResult.Success(ImpromptuTestFixtures.PHOTO), result)
                    assertEquals(type, source.uploadedContentType)
                    assertEquals(size, source.uploadedSize)
                }
            }
            assertEquals(4, source.calls)
        }

    @Test
    fun uploadedReservationMustStillBeUsableAfterSourceCompletes() =
        runTest {
            val invalid =
                listOf(
                    ImpromptuTestFixtures.RESERVATION.copy(reference = " "),
                    ImpromptuTestFixtures.RESERVATION.copy(
                        reservationExpiresAt = ImpromptuTestFixtures.NOW.toString(),
                    ),
                )
            for (reservation in invalid) {
                val source = FakeImpromptuDataSource().apply { this.reservation = reservation }
                val result = repository(source).uploadThumbnail(PhotoMimeType.JPEG, byteArrayOf(1))
                assertFailure(ImpromptuFailure.InvalidPhoto, result)
                assertEquals(1, source.calls)
            }
        }

    @Test
    fun malformedReservationIsUnavailable() =
        runTest {
            val source =
                FakeImpromptuDataSource().apply {
                    reservation = reservation.copy(reservationExpiresAt = "invalid")
                }
            val result = repository(source).uploadThumbnail(PhotoMimeType.JPEG, byteArrayOf(1))
            assertFailure(ImpromptuFailure.Unavailable, result)
        }

    @Test
    fun invalidPhotoPreventsCreate() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            val expiry = ImpromptuTestFixtures.NOW
            val invalid =
                listOf(
                    ImpromptuTestFixtures.PHOTO.copy(reference = " "),
                    ImpromptuTestFixtures.PHOTO.copy(reservationExpiresAt = expiry),
                )
            for (photo in invalid) {
                val draft = ImpromptuTestFixtures.DRAFT.copy(photo = photo)
                assertFailure(ImpromptuFailure.InvalidPhoto, repository.createImpromptu(draft))
            }
            assertEquals(0, source.calls)
        }

    @Test
    fun nonMinuteTimesAreRejectedWithoutRounding() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            val draft = ImpromptuTestFixtures.DRAFT
            val invalid =
                listOf(
                    draft.copy(startsTime = ImpromptuTestFixtures.STARTS_TIME.withSecond(1)),
                    draft.copy(startsTime = ImpromptuTestFixtures.STARTS_TIME.withNano(1)),
                    draft.copy(recruitmentDeadline = draft.recruitmentDeadline.withSecond(1)),
                    draft.copy(recruitmentDeadline = draft.recruitmentDeadline.withNano(1)),
                )
            for (input in invalid) {
                assertFailure(ImpromptuFailure.InvalidRequest, repository.createImpromptu(input))
            }
            assertEquals(0, source.calls)
        }

    @Test
    fun eachExplicitCreatePreservesKstAndOptionalTime() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            val expected = YappResult.Success(ImpromptuTestFixtures.CREATED_ID)
            assertEquals(expected, repository.createImpromptu(ImpromptuTestFixtures.DRAFT))
            val request = source.createRequests.single()
            assertEquals("2027-01-02", request["startsDate"]?.jsonPrimitive?.content)
            assertEquals(JsonNull, request["startsTime"])
            assertEquals("2027-01-01", request["recruitmentDeadlineDate"]?.jsonPrimitive?.content)
            assertEquals("23:00", request["recruitmentDeadlineTime"]?.jsonPrimitive?.content)
            val startsTime = ImpromptuTestFixtures.STARTS_TIME
            val timed = ImpromptuTestFixtures.DRAFT.copy(startsTime = startsTime)
            assertEquals(expected, repository.createImpromptu(timed))
            assertEquals(2, source.calls)
        }

    @Test
    fun invalidFieldsAndExpiredKstDeadlineNeverReachCreate() =
        runTest {
            val source = FakeImpromptuDataSource()
            val repository = repository(source)
            val draft = ImpromptuTestFixtures.DRAFT
            val invalid =
                listOf(
                    draft.copy(title = "x".repeat(31)),
                    draft.copy(capacity = 31),
                    draft.copy(recruitmentDeadline = LocalDateTime.of(2027, 1, 1, 9, 0)),
                    draft.copy(recruitmentDeadline = draft.startsDate.plusDays(1).atStartOfDay()),
                )
            for (input in invalid) {
                assertFailure(ImpromptuFailure.InvalidRequest, repository.createImpromptu(input))
            }
            assertEquals(0, source.calls)
        }

    @Test
    fun nonHttpFailuresDistinguishCreationAndNeverRetry() =
        runTest {
            val cases = listOf(IOException(), SerializationException(), IllegalStateException())
            for (failure in cases) {
                val source = FakeImpromptuDataSource().apply { this.failure = failure }
                val repository = repository(source)
                val read = repository.fetchDetail(ImpromptuTestFixtures.ID)
                assertFailure(ImpromptuFailure.Unavailable, read)
                assertEquals(1, source.calls)
                val creation = repository.createImpromptu(ImpromptuTestFixtures.DRAFT)
                assertFailure(ImpromptuFailure.CreationUnconfirmed, creation)
                assertEquals(2, source.calls)
            }
        }

    @Test
    fun nonPositiveCreatedIdIsUnconfirmedWithoutRetry() =
        runTest {
            for (id in listOf(0L, -1L)) {
                val source = FakeImpromptuDataSource().apply { createdId = id }
                val result = repository(source).createImpromptu(ImpromptuTestFixtures.DRAFT)
                assertFailure(ImpromptuFailure.CreationUnconfirmed, result)
                assertEquals(1, source.calls)
            }
        }

    @Test
    fun putErrorsRemainUploadFailures() =
        runTest {
            val source =
                FakeImpromptuDataSource().apply {
                    failure = ImpromptuUploadException(IOException())
                }
            val result = repository(source).uploadThumbnail(PhotoMimeType.JPEG, byteArrayOf(1))
            assertFailure(ImpromptuFailure.UploadFailed, result)
            assertEquals(1, source.calls)
        }

    @Test
    fun cancellationPropagatesFromEveryOperation() =
        runTest {
            val source = FakeImpromptuDataSource().apply { failure = CancellationException() }
            val repository = repository(source)
            val operations: List<suspend () -> Any> =
                listOf(
                    { repository.fetchDetail(ImpromptuTestFixtures.ID) },
                    { repository.fetchParticipants(ImpromptuTestFixtures.ID) },
                    { repository.fetchThumbnailImage(ImpromptuTestFixtures.ID) },
                    { repository.uploadThumbnail(PhotoMimeType.JPEG, byteArrayOf(1)) },
                    { repository.createImpromptu(ImpromptuTestFixtures.DRAFT) },
                )
            for (operation in operations) {
                assertTrue(runCatching { operation() }.exceptionOrNull() is CancellationException)
            }
            assertEquals(operations.size, source.calls)
        }

    private fun repository(source: ImpromptuDataSource): ImpromptuRepositoryImpl {
        val clock = ImpromptuTestFixtures.CLOCK
        return ImpromptuRepositoryImpl(source, clock)
    }

    private fun assertFailure(
        expected: ImpromptuFailure,
        actual: YappResult<*, ImpromptuFailure>,
    ) = assertEquals(YappResult.Failure(expected), actual)
}
