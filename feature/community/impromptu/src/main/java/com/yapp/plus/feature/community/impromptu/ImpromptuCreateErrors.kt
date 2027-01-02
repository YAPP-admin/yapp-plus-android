package com.yapp.plus.feature.community.impromptu

data class ImpromptuCreateErrors(
    val title: Boolean = false,
    val body: Boolean = false,
    val capacity: Boolean = false,
    val deadline: ImpromptuDeadlineError? = null,
)

enum class ImpromptuDeadlineError {
    Past,
    AfterStartTime,
    AfterStartDate,
}
