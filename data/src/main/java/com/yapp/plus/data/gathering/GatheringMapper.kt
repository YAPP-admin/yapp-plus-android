package com.yapp.plus.data.gathering

import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringComment
import com.yapp.plus.domain.gathering.model.GatheringParticipant
import com.yapp.plus.domain.gathering.model.GatheringParticipants
import com.yapp.plus.domain.gathering.model.GatheringPost
import com.yapp.plus.domain.profile.model.UserPosition
import java.net.URI
import java.time.Instant

internal fun String?.imageUrl(): String? =
    this?.takeIf {
        runCatching {
            val uri = URI(it)
            uri.scheme == "https" && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

internal fun GatheringCardResponse.toDomain(): GatheringCard {
    require(id > 0 && participantCount >= 0 && capacity >= participantCount)
    require(type == "GATHERING" && recruitmentStatus in setOf("RECRUITING", "CLOSED"))
    Instant.parse(recruitmentClosesAt)
    return GatheringCard(
        id,
        title,
        subtitle,
        thumbnailReference.imageUrl(),
        recruitmentClosesAt,
        recruitmentStatus == "RECRUITING",
        participantCount,
        capacity,
    )
}

internal fun GatheringParticipantsResponse.toDomain(): GatheringParticipants {
    require(id > 0 && participantCount >= 0 && capacity >= participantCount)
    return GatheringParticipants(
        id,
        title,
        subtitle,
        thumbnailReference.imageUrl(),
        participantCount,
        capacity,
        participants.map { person ->
            require(person.role in setOf("LEADER", "MEMBER"))
            GatheringParticipant(
                person.name,
                person.role == "LEADER",
                person.generationNumber,
                UserPosition.entries.find { it.name == person.position },
            )
        },
    )
}

internal fun GatheringActivityPostResponse.toDomain(): GatheringPost {
    validatePost(id, week, createdAt, likeCount, commentCount)
    require(photoCount in 1..10)
    return GatheringPost(
        id,
        week,
        createdAt,
        authorId,
        authorName,
        null,
        body,
        photoPreviewReferences.mapNotNull { it.imageUrl() },
        photoCount,
        likeCount,
        commentCount,
        likedByMe,
    )
}

internal fun GatheringActivityPostDetailResponse.toDomain(): GatheringPost {
    validatePost(id, week, createdAt, likeCount, commentCount)
    require(photoUrls.size in 1..10 && photoReferences.size == photoUrls.size)
    val urls = photoUrls.map { requireNotNull(it.imageUrl()) }
    return GatheringPost(
        id,
        week,
        createdAt,
        authorId,
        authorName,
        authorProfileImageUrl.imageUrl(),
        body,
        urls,
        urls.size,
        likeCount,
        commentCount,
        likedByMe,
    )
}

internal fun GatheringCommentResponse.toDomain(): GatheringComment {
    require(id > 0)
    Instant.parse(createdAt)
    return GatheringComment(
        id,
        authorId,
        authorName,
        authorProfileImageUrl.imageUrl(),
        body,
        createdAt,
        edited,
    )
}

private fun validatePost(
    id: Long,
    week: Int,
    createdAt: String,
    likes: Long,
    comments: Long,
) {
    require(id > 0 && week in 1..14 && likes >= 0 && comments >= 0)
    Instant.parse(createdAt)
}

internal fun String?.validatedCursor(): String? {
    require(this == null || (isNotBlank() && length <= 512))
    return this
}
