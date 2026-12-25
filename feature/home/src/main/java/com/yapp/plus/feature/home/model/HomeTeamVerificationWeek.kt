package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.session.model.SessionType
import com.yapp.plus.domain.time.SEOUL_ZONE
import java.time.Instant

internal fun isTeamVerificationWeek(
    session: CurrentWeekSessionUiModel?,
    now: Instant,
): Boolean {
    if (session?.type != SessionType.TEAM) return false
    val weekStart = session.weekStartDate ?: return false
    val weekEnd = session.weekEndDate ?: return false
    val sessionDate = session.sessionDate ?: return false
    val today = now.atZone(SEOUL_ZONE).toLocalDate()
    return sessionDate in weekStart..weekEnd && today in weekStart..weekEnd
}
