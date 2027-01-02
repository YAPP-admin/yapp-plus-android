package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditRules
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

internal val ImpromptuCreateState.selectedTime: LocalTime?
    get() = startsTime.takeUnless { isTimeUndecided }

internal val ImpromptuCreateState.deadline: LocalDateTime?
    get() = deadlineDate?.let { date -> deadlineTime?.let(date::atTime) }

internal fun ImpromptuCreateState.hasValidFields(now: Instant): Boolean =
    ImpromptuCreationRules.isValidInput(
        title = title,
        body = body,
        startsDate = startsDate,
        startsTime = selectedTime,
        deadline = deadline,
        capacity = capacity.toIntOrNull(),
        now = now,
    )

internal fun ImpromptuCreateState.validationErrors(now: Instant): ImpromptuCreateErrors =
    ImpromptuCreateErrors(
        title = title.isNotEmpty() && (title.isBlank() || title.length > ImpromptuCreationRules.MAX_TITLE_LENGTH),
        body = body.isNotEmpty() && (body.isBlank() || body.length > ImpromptuCreationRules.MAX_BODY_LENGTH),
        capacity =
            capacity.isNotEmpty() &&
                (
                    capacity.toIntOrNull()?.let {
                        it !in ImpromptuCreationRules.MIN_CAPACITY..ImpromptuCreationRules.MAX_CAPACITY
                    } ?: true
                ),
        deadline =
            deadline?.let { deadline ->
                val start = startsDate
                val time = selectedTime
                when {
                    !deadline.isAfter(LocalDateTime.ofInstant(now, ImpromptuCreationRules.timeZone)) ->
                        ImpromptuDeadlineError.Past
                    start != null && time != null && deadline.isAfter(start.atTime(time)) ->
                        ImpromptuDeadlineError.AfterStartTime
                    start != null && deadline.toLocalDate().isAfter(start) ->
                        ImpromptuDeadlineError.AfterStartDate
                    else -> null
                }
            },
    )

/** Sleep until the minute-precision deadline; recheck at most every minute for clock adjustments. */
internal fun ImpromptuCreateState.validationRefreshDelay(now: Instant): Long =
    deadline?.atZone(ImpromptuCreationRules.timeZone)?.toInstant()?.let {
        if (it.isAfter(now)) Duration.between(now, it).toMillis().coerceIn(1L, 60_000L) else 60_000L
    } ?: 60_000L

internal fun ImpromptuCreateState.hasValidEditFields(
    original: ImpromptuDetail,
    now: Instant,
): Boolean =
    ImpromptuEditRules.isValidInput(
        original = original,
        title = title,
        body = body,
        startsDate = startsDate,
        startsTime = selectedTime,
        deadline = deadline,
        capacity = capacity.toIntOrNull(),
        openChatUrl = openChatUrl,
        now = now,
    )

internal fun ImpromptuCreateState.withOriginalSchedule(detail: ImpromptuDetail): ImpromptuCreateState {
    val deadline = LocalDateTime.ofInstant(detail.recruitmentDeadlineAt, ImpromptuCreationRules.timeZone)
    return copy(
        startsDate = detail.card.startsDate,
        startsTime = detail.card.startsTime,
        isTimeUndecided = detail.card.startsTime == null,
        deadlineDate = deadline.toLocalDate(),
        deadlineTime = deadline.toLocalTime(),
        capacity = detail.card.capacity.toString(),
    )
}

internal fun ImpromptuCreateState.toDraft(photo: ImpromptuUploadedPhoto) =
    ImpromptuDraft(
        title = title,
        body = body,
        photo = photo,
        startsDate = requireNotNull(startsDate),
        startsTime = selectedTime,
        recruitmentDeadline = requireNotNull(deadline),
        capacity = capacity.toInt(),
        openChatUrl = openChatUrl.takeUnless { it.isBlank() },
    )

internal fun ImpromptuCreateState.toEditDraft(photo: ImpromptuUploadedPhoto?) =
    ImpromptuEditDraft(
        title = title,
        body = body,
        photo = photo,
        startsDate = requireNotNull(startsDate),
        startsTime = selectedTime,
        recruitmentDeadline = requireNotNull(deadline),
        capacity = capacity.toInt(),
        openChatUrl = openChatUrl.takeUnless { it.isBlank() },
    )

internal fun SavedStateHandle.restoreImpromptuForm() =
    ImpromptuCreateState(
        title = this[ImpromptuCreateEvent.Field.Title.name] ?: "",
        body = this[ImpromptuCreateEvent.Field.Body.name] ?: "",
        capacity = this[ImpromptuCreateEvent.Field.Capacity.name] ?: "",
        openChatUrl = this[ImpromptuCreateEvent.Field.OpenChat.name] ?: "",
        startsDate = parseSaved(START_DATE, LocalDate::parse),
        startsTime = parseSaved(START_TIME, LocalTime::parse),
        deadlineDate = parseSaved(DEADLINE_DATE, LocalDate::parse),
        deadlineTime = parseSaved(DEADLINE_TIME, LocalTime::parse),
        isTimeUndecided = this[UNDECIDED] ?: false,
    )

internal fun SavedStateHandle.saveImpromptuForm(form: ImpromptuCreateState) {
    this[ImpromptuCreateEvent.Field.Title.name] = form.title
    this[ImpromptuCreateEvent.Field.Body.name] = form.body
    this[ImpromptuCreateEvent.Field.Capacity.name] = form.capacity
    this[ImpromptuCreateEvent.Field.OpenChat.name] = form.openChatUrl
    this[START_DATE] = form.startsDate?.toString()
    this[START_TIME] = form.startsTime?.toString()
    this[DEADLINE_DATE] = form.deadlineDate?.toString()
    this[DEADLINE_TIME] = form.deadlineTime?.toString()
    this[UNDECIDED] = form.isTimeUndecided
}

private fun <T> SavedStateHandle.parseSaved(
    key: String,
    parse: (String) -> T,
): T? = get<String>(key)?.let { runCatching { parse(it) }.getOrNull() }

private const val START_DATE = "impromptuStartDate"
private const val START_TIME = "impromptuStartTime"
private const val DEADLINE_DATE = "impromptuDeadlineDate"
private const val DEADLINE_TIME = "impromptuDeadlineTime"
private const val UNDECIDED = "impromptuTimeUndecided"
