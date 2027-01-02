package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.gathering.model.ImpromptuCard
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipant
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.impromptu.model.ImpromptuThumbnailImage
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.profile.model.UserPosition
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

internal object ImpromptuFeatureFixtures {
    const val ID = 7L
    const val CREATED_ID = 9L
    const val IMAGE = "https://images.test/old.png"
    const val NEW_IMAGE = "https://images.test/new.png"
    val now: Instant = Instant.parse("2027-01-01T00:00:00Z")
    val clock: Clock = Clock.fixed(now, ZoneOffset.UTC)
    val date: LocalDate = LocalDate.of(2027, 1, 2)
    val host =
        ImpromptuParticipant("host", UserPosition.PM, isHost = true, isMe = false, teamName = null)
    val me = ImpromptuParticipant("me", null, isHost = false, isMe = true, teamName = null)
    val card =
        ImpromptuCard(
            id = ID,
            title = "title",
            body = "body",
            thumbnailUrl = IMAGE,
            startsDate = date,
            startsTime = LocalTime.of(18, 30),
            isRecruiting = true,
            participantCount = 1,
            capacity = 2,
        )
    val detail =
        ImpromptuDetail(
            card = card,
            recruitmentDeadlineAt = now.plusSeconds(3600),
            manuallyClosedAt = null,
            openChatUrl = null,
        )
    val people =
        ImpromptuParticipants(participantCount = 1, capacity = 2, participants = listOf(host))
    val image = ImpromptuThumbnailImage(NEW_IMAGE, now.plusSeconds(300))
    val local = ImpromptuLocalPhoto(PhotoMimeType.PNG, byteArrayOf(1, 2, 3))
    val uploaded = ImpromptuUploadedPhoto("photo-ref", now.plusSeconds(3600))
}
