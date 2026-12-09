package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.formatter.AppDateFormatter
import java.time.format.DateTimeFormatter

internal val teamTimeFormat: DateTimeFormatter get() = AppDateFormatter.timeHourMinute
