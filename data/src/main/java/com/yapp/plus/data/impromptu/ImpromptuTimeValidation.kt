package com.yapp.plus.data.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import java.time.temporal.ChronoUnit

internal fun ImpromptuDraft.hasMinuteTimes(): Boolean =
    startsTime == startsTime?.truncatedTo(ChronoUnit.MINUTES) &&
        recruitmentDeadline == recruitmentDeadline.truncatedTo(ChronoUnit.MINUTES)
