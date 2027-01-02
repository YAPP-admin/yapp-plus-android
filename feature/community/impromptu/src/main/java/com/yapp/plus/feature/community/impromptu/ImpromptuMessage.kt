package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.core.designsystem.R as DSR

internal enum class ImpromptuMessage(
    val resource: Int,
) {
    PhotoFailed(DSR.string.gathering_photo_failed),
    ChatFailed(DSR.string.impromptu_chat_failed),
}
