package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules

internal object ImpromptuApi {
    const val COLLECTION_PATH = "impromptus"
    const val THUMBNAIL_PRESIGN_PATH = "$COLLECTION_PATH/thumbnail-images/presign"
    private const val PARTICIPANTS_SEGMENT = "participants"
    private const val THUMBNAIL_IMAGE_SEGMENT = "thumbnail-image"
    private const val CURRENT_USER_SEGMENT = "me"

    const val CONTENT_TYPE_FIELD = "contentType"
    const val SIZE_BYTES_FIELD = "sizeBytes"
    const val CHECKSUM_SHA256_FIELD = "checksumSha256"
    const val TITLE_FIELD = "title"
    const val BODY_FIELD = "body"
    const val THUMBNAIL_REFERENCE_FIELD = "thumbnailReference"
    const val STARTS_DATE_FIELD = "startsDate"
    const val STARTS_TIME_FIELD = "startsTime"
    const val RECRUITMENT_DEADLINE_DATE_FIELD = "recruitmentDeadlineDate"
    const val RECRUITMENT_DEADLINE_TIME_FIELD = "recruitmentDeadlineTime"
    const val CAPACITY_FIELD = "capacity"
    const val OPEN_CHAT_URL_FIELD = "openChatUrl"
    const val ERROR_CODE_FIELD = "code"
    const val INVALID_PHOTO_ERROR_CODE = "INVALID_IMPROMPTU_PHOTO"

    const val CARD_TYPE = "IMPROMPTU"
    const val RECRUITING_STATUS = "RECRUITING"
    const val CLOSED_STATUS = "CLOSED"
    const val MIN_ID = 1L
    const val MIN_PARTICIPANT_COUNT = 0
    const val MIN_CAPACITY = ImpromptuCreationRules.MIN_CAPACITY
    const val MAX_CAPACITY = ImpromptuCreationRules.MAX_CAPACITY
    const val MIN_PHOTO_BYTES = 1
    const val MAX_PHOTO_BYTES = ImpromptuCreationRules.MAX_PHOTO_BYTES
    const val HTTPS_SCHEME = "https"
    val RECRUITMENT_STATUSES = setOf(RECRUITING_STATUS, CLOSED_STATUS)

    fun detailPath(id: Long): String = "$COLLECTION_PATH/$id"

    fun participantsPath(id: Long): String = "${detailPath(id)}/$PARTICIPANTS_SEGMENT"

    fun myParticipationPath(id: Long): String = "${participantsPath(id)}/$CURRENT_USER_SEGMENT"

    fun thumbnailPath(id: Long): String = "${detailPath(id)}/$THUMBNAIL_IMAGE_SEGMENT"
}
