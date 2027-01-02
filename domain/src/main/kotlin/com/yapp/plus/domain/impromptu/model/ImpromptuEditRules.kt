package com.yapp.plus.domain.impromptu.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

object ImpromptuEditRules {
    fun mode(
        detail: ImpromptuDetail,
        now: Instant,
    ): ImpromptuEditMode {
        val startsAt = startsAt(detail)
        val closesAt = detail.manuallyClosedAt ?: detail.recruitmentDeadlineAt
        return when {
            !now.isBefore(startsAt) -> ImpromptuEditMode.Started
            !detail.card.isRecruiting || !now.isBefore(closesAt) -> ImpromptuEditMode.Closed
            else -> ImpromptuEditMode.Recruiting
        }
    }

    fun startsAt(detail: ImpromptuDetail): Instant =
        (
            detail.card.startsTime?.let(detail.card.startsDate::atTime)
                ?: detail.card.startsDate
                    .plusDays(1)
                    .atStartOfDay()
        ).atZone(ImpromptuCreationRules.timeZone)
            .toInstant()

    fun nextBoundary(
        detail: ImpromptuDetail,
        now: Instant,
    ): Instant? =
        when (mode(detail, now)) {
            ImpromptuEditMode.Recruiting -> minOf(detail.recruitmentDeadlineAt, startsAt(detail))
            ImpromptuEditMode.Closed -> startsAt(detail)
            ImpromptuEditMode.Started -> null
        }

    fun isHost(participants: List<ImpromptuParticipant>): Boolean = participants.any { it.isHost && it.isMe }

    fun isValidInput(
        original: ImpromptuDetail,
        title: String,
        body: String,
        startsDate: LocalDate?,
        startsTime: LocalTime?,
        deadline: LocalDateTime?,
        capacity: Int?,
        openChatUrl: String?,
        now: Instant,
    ): Boolean {
        val mode = mode(original, now)
        if (mode == ImpromptuEditMode.Started) return false
        if (listOfNotNull(title, body, openChatUrl).any { '\u0000' in it }) return false
        val scheduleChanged =
            startsDate != original.card.startsDate ||
                startsTime != original.card.startsTime ||
                deadline != originalDeadline(original) ||
                capacity != original.card.capacity
        if (mode == ImpromptuEditMode.Closed && scheduleChanged) return false
        return ImpromptuCreationRules.isValidInput(
            title = title,
            body = body,
            startsDate = startsDate,
            startsTime = startsTime,
            deadline = deadline,
            capacity = capacity,
            now = now,
            requireFutureDeadline = mode == ImpromptuEditMode.Recruiting,
        )
    }

    private fun originalDeadline(detail: ImpromptuDetail): LocalDateTime =
        LocalDateTime.ofInstant(detail.recruitmentDeadlineAt, ImpromptuCreationRules.timeZone)

    fun isValidDraft(
        original: ImpromptuDetail,
        draft: ImpromptuEditDraft,
        now: Instant,
    ): Boolean =
        isValidInput(
            original,
            draft.title,
            draft.body,
            draft.startsDate,
            draft.startsTime,
            draft.recruitmentDeadline,
            draft.capacity,
            draft.openChatUrl,
            now,
        )
}
