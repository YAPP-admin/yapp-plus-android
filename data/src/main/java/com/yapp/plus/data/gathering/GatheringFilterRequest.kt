package com.yapp.plus.data.gathering

import com.yapp.plus.data.impromptu.ImpromptuApi
import com.yapp.plus.domain.gathering.model.GatheringFilter

internal fun GatheringFilter.toApiValue(): String =
    when (this) {
        GatheringFilter.ALL -> "ALL"
        GatheringFilter.GATHERING -> "GATHERING"
        GatheringFilter.FLASH -> ImpromptuApi.CARD_TYPE
    }
