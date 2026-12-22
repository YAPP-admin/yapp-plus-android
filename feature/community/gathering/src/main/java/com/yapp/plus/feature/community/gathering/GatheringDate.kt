package com.yapp.plus.feature.community.gathering

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import java.time.Instant

internal fun gatheringDate(value: String): String =
    AppDateFormatter.seoulMonthDayDotDayOfWeekTime.format(Instant.parse(value))
