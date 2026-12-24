package com.yapp.plus.feature.home.team.verification.model

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import java.time.format.DateTimeFormatter

val teamTimeFormat: DateTimeFormatter get() = AppDateFormatter.timeHourMinute
val homeSessionStartFormat: DateTimeFormatter get() = AppDateFormatter.dayOfMonthTime
