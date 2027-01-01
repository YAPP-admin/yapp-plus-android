package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

internal object ImpromptuTestFixtures {
    const val ID = 7L
    const val CREATED_ID = 9L
    const val MAX_PHOTO_BYTES = 10 * 1024 * 1024
    const val PHOTO_CONTENT = "sample-photo"
    const val PHOTO_REFERENCE = "photo-ref"
    const val RESERVATION_EXPIRY = "2027-01-01T01:00:00Z"
    private const val PARTICIPANT_COUNT = 31
    val NOW: Instant = Instant.parse("2027-01-01T00:00:00Z")
    val CLOCK: Clock = Clock.fixed(NOW, ZoneOffset.UTC)
    val STARTS_TIME: LocalTime = LocalTime.of(18, 30)
    val PHOTO = ImpromptuUploadedPhoto(PHOTO_REFERENCE, Instant.parse(RESERVATION_EXPIRY))
    val DRAFT =
        ImpromptuDraft(
            title = "title",
            body = "body",
            photo = PHOTO,
            startsDate = LocalDate.of(2027, 1, 2),
            startsTime = null,
            recruitmentDeadline = LocalDateTime.of(2027, 1, 1, 23, 0),
            capacity = 2,
            openChatUrl = null,
        )
    val DETAIL =
        ImpromptuDetailResponse(
            id = ID,
            title = "title",
            body = "body",
            thumbnailUrl = null,
            recruitmentStatus = "RECRUITING",
            startsDate = "2027-01-02",
            startsTime = null,
            participantCount = PARTICIPANT_COUNT,
            capacity = 2,
            recruitmentDeadlineAt = "2027-01-01T09:00:00Z",
            manuallyClosedAt = null,
            openChatUrl = null,
        )
    val PARTICIPANTS =
        ImpromptuParticipantsResponse(
            participantCount = PARTICIPANT_COUNT,
            capacity = 2,
            participants =
                List(PARTICIPANT_COUNT) { index ->
                    ImpromptuParticipantResponse(
                        name = index.toString(),
                        position = null,
                        isHost = index == 0,
                        isMe = false,
                        teamName = null,
                    )
                },
        )
    val THUMBNAIL =
        ImpromptuImageResponse(
            url = "https://images.test/photo",
            expiresAt = "2027-01-01T00:05:00Z",
        )
    val RESERVATION =
        ImpromptuPhotoReservation(
            reference = PHOTO_REFERENCE,
            uploadUrl = "https://uploads.test/photo",
            uploadHeaders = emptyMap(),
            uploadExpiresAt = "2027-01-01T00:05:00Z",
            reservationExpiresAt = RESERVATION_EXPIRY,
        )
}
