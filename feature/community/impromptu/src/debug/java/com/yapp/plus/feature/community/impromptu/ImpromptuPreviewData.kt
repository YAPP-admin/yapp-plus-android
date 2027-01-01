package com.yapp.plus.feature.community.impromptu

import android.content.Context
import com.yapp.plus.domain.gathering.model.ImpromptuCard
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipant
import com.yapp.plus.domain.profile.model.UserPosition
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import com.yapp.plus.core.designsystem.R as DSR

internal data class ImpromptuPreviewData(
    val detail: ImpromptuDetail,
    val participants: List<ImpromptuParticipant>,
)

internal fun Context.impromptuPreviewData(): ImpromptuPreviewData {
    val members =
        listOf(
            DSR.string.impromptu_preview_host to UserPosition.PM,
            DSR.string.impromptu_preview_designer to UserPosition.DESIGN,
            DSR.string.impromptu_preview_web to UserPosition.WEB,
            DSR.string.impromptu_preview_android to UserPosition.ANDROID,
            DSR.string.impromptu_preview_ios to UserPosition.IOS,
        ).mapIndexed { index, (name, role) ->
            ImpromptuParticipant(
                getString(name),
                role,
                isHost = index == 0,
                isMe = false,
                teamName = getString(DSR.string.impromptu_preview_team, index + 1),
            )
        }
    return ImpromptuPreviewData(
        detail =
            ImpromptuDetail(
                ImpromptuCard(
                    id = 1,
                    title = getString(DSR.string.impromptu_preview_title),
                    body = getString(DSR.string.impromptu_preview_body),
                    thumbnailUrl = null,
                    startsDate = LocalDate.of(2026, 3, 21),
                    startsTime = LocalTime.of(18, 30),
                    isRecruiting = true,
                    participantCount = 5,
                    capacity = 8,
                ),
                recruitmentDeadlineAt = Instant.parse("2026-03-20T14:59:00Z"),
                manuallyClosedAt = null,
                openChatUrl = null,
            ),
        participants = members,
    )
}

internal fun Context.impromptuCreatePreviewState() =
    ImpromptuCreateState(
        title = getString(DSR.string.impromptu_preview_run_title),
        body = getString(DSR.string.impromptu_preview_create_body),
        photoUri = "android.resource://$packageName/${DSR.drawable.graphic_auth_complete}",
        startsDate = LocalDate.of(2026, 3, 21),
        startsTime = LocalTime.of(18, 30),
        deadlineDate = LocalDate.of(2026, 3, 19),
        deadlineTime = LocalTime.of(23, 59),
        capacity = "10",
        openChatUrl = getString(DSR.string.impromptu_preview_run_chat),
        canSubmit = true,
    )
