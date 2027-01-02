package com.yapp.plus.feature.community.impromptu

import java.time.LocalDate
import java.time.LocalTime

data class ImpromptuCreateState(
    val title: String = "",
    val body: String = "",
    val photoUri: String? = null,
    val startsDate: LocalDate? = null,
    val startsTime: LocalTime? = null,
    val isTimeUndecided: Boolean = false,
    val deadlineDate: LocalDate? = null,
    val deadlineTime: LocalTime? = null,
    val capacity: String = "",
    val openChatUrl: String = "",
    val isEditable: Boolean = true,
    val canSubmit: Boolean = false,
    val errors: ImpromptuCreateErrors = ImpromptuCreateErrors(),
    val isEditMode: Boolean = false,
    val isScheduleEditable: Boolean = true,
    val existingPhotoUrl: String? = null,
    val isStarted: Boolean = false,
)
