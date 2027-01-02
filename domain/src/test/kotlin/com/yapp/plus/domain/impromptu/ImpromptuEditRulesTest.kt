package com.yapp.plus.domain.impromptu

import com.yapp.plus.domain.gathering.model.ImpromptuCard
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuEditDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditMode
import com.yapp.plus.domain.impromptu.model.ImpromptuEditRules
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipant
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class ImpromptuEditRulesTest {
    private val date = LocalDate.of(2027, 1, 2)
    private val deadline = Instant.parse("2027-01-02T05:00:00Z")
    private val before = deadline.minusSeconds(60)
    private val original =
        ImpromptuDetail(
            ImpromptuCard(7, "old", "body", null, date, LocalTime.of(18, 0), true, 35, 10),
            deadline,
            null,
            "raw",
        )
    private val draft =
        ImpromptuEditDraft(
            "new",
            "new body",
            ImpromptuUploadedPhoto("new-reservation", deadline.plusSeconds(3600)),
            date,
            LocalTime.of(18, 0),
            date.atTime(14, 0),
            10,
            null,
        )

    @Test fun allowsAllRecruitingFieldsButRejectsPastDeadline() {
        assertEquals(ImpromptuEditMode.Recruiting, ImpromptuEditRules.mode(original, before))
        assertTrue(ImpromptuEditRules.isValidDraft(original, draft.copy(capacity = 2, startsTime = null), before))
        assertFalse(
            ImpromptuEditRules.isValidDraft(original, draft.copy(recruitmentDeadline = date.atTime(13, 0)), before),
        )
    }

    @Test fun closedAllowsContentAndReplacementPhotoWhileKeepingScheduledValues() {
        assertEquals(ImpromptuEditMode.Closed, ImpromptuEditRules.mode(original, deadline))
        assertTrue(ImpromptuEditRules.isValidDraft(original, draft, deadline))
        assertFalse(ImpromptuEditRules.isValidDraft(original, draft.copy(capacity = 20), deadline))
        assertFalse(ImpromptuEditRules.isValidDraft(original, draft.copy(startsTime = null), deadline))
        assertFalse(
            ImpromptuEditRules.isValidDraft(original, draft.copy(recruitmentDeadline = date.atTime(13, 0)), deadline),
        )
        val manual = original.copy(manuallyClosedAt = before.minusSeconds(1))
        assertEquals(ImpromptuEditMode.Closed, ImpromptuEditRules.mode(manual, before))
        assertTrue(ImpromptuEditRules.isValidDraft(manual, draft, before))
    }

    @Test fun rejectsAfterStartAndUndecidedTimeAtKoreanEndOfDay() {
        assertFalse(ImpromptuEditRules.isValidDraft(original, draft, Instant.parse("2027-01-02T09:00:00Z")))
        val undecided = original.copy(card = original.card.copy(startsTime = null))
        assertTrue(
            ImpromptuEditRules.isValidDraft(
                undecided,
                draft.copy(startsTime = null),
                Instant.parse("2027-01-02T14:59:59Z"),
            ),
        )
        assertFalse(
            ImpromptuEditRules.isValidDraft(
                undecided,
                draft.copy(startsTime = null),
                Instant.parse("2027-01-02T15:00:00Z"),
            ),
        )
    }

    @Test fun keepingPhotoDoesNotBypassScheduleOrStartRules() {
        val keepPhoto = draft.copy(photo = null)
        assertTrue(ImpromptuEditRules.isValidDraft(original, keepPhoto, before))
        assertTrue(ImpromptuEditRules.isValidDraft(original, keepPhoto, deadline))
        assertFalse(ImpromptuEditRules.isValidDraft(original, keepPhoto.copy(capacity = 20), deadline))
        assertFalse(ImpromptuEditRules.isValidDraft(original, keepPhoto, Instant.parse("2027-01-02T09:00:00Z")))
    }

    @Test fun hostRequiresBothPositiveFlags() {
        val host = ImpromptuParticipant("host", null, true, false, null)
        val me = ImpromptuParticipant("me", null, false, true, null)
        assertFalse(ImpromptuEditRules.isHost(listOf(host, me)))
        assertTrue(ImpromptuEditRules.isHost(listOf(host.copy(isMe = true))))
    }
}
