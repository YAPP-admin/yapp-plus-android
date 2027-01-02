package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.core.designsystem.R as DSR

internal enum class ImpromptuMessage(
    val resource: Int,
) {
    Joined(DSR.string.impromptu_joined),
    Cancelled(DSR.string.impromptu_cancelled),
    RecruitmentClosed(DSR.string.impromptu_closed),
    RequestFailed(DSR.string.gathering_action_failed),
    Forbidden(DSR.string.gathering_forbidden),
    EditUnconfirmed(DSR.string.impromptu_edit_unconfirmed),
    EditConflict(DSR.string.impromptu_edit_conflict),
    EditStarted(DSR.string.impromptu_edit_started),
    Edited(DSR.string.impromptu_edited),
    InvalidInput(DSR.string.impromptu_invalid_input),
    CreationUnconfirmed(DSR.string.impromptu_creation_unconfirmed),
    InvalidPhoto(DSR.string.impromptu_invalid_photo),
    PhotoFailed(DSR.string.gathering_photo_failed),
    ChatFailed(DSR.string.impromptu_chat_failed),
}
