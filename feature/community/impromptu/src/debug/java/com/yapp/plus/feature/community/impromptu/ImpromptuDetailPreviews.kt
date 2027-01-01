package com.yapp.plus.feature.community.impromptu

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DSR

internal fun Context.impromptuDetailPreviewState(): ImpromptuDetailState.Content {
    val data = impromptuPreviewData()
    return ImpromptuDetailState.Content(
        detail = data.detail,
        members =
            ImpromptuMembersState.Content(
                participantCount = 5,
                capacity = 8,
                members = data.participants.map { ImpromptuMemberUi(it, 29) },
            ),
        action = ImpromptuDetailAction.Join,
    )
}

internal fun Context.impromptuJoinedPreviewState(): ImpromptuDetailState.Content {
    val state = impromptuDetailPreviewState()
    val people = state.members as ImpromptuMembersState.Content
    val me =
        people.members[1].participant.copy(
            name = getString(DSR.string.impromptu_preview_me),
            isMe = true,
        )
    val members = people.members.take(1) + ImpromptuMemberUi(me, 29) + people.members.drop(1)
    return state.copy(
        detail =
            state.detail.copy(
                card = state.detail.card.copy(participantCount = 6),
                openChatUrl = getString(DSR.string.impromptu_preview_chat),
            ),
        members = people.copy(participantCount = 6, members = members),
        action = ImpromptuDetailAction.Cancel,
    )
}

internal fun Context.impromptuHostPreviewState(): ImpromptuDetailState.Content {
    val state = impromptuJoinedPreviewState()
    val people = state.members as ImpromptuMembersState.Content
    val names =
        listOf(
            DSR.string.impromptu_preview_me,
            DSR.string.impromptu_preview_seo,
            DSR.string.impromptu_preview_park,
        )
    val members =
        listOf(people.members[1], people.members[1], people.members[0])
            .mapIndexed { index, member ->
                member.copy(
                    participant =
                        member.participant.copy(
                            name = getString(names[index]),
                            isHost = index == 0,
                            isMe = index == 0,
                        ),
                )
            }
    return state.copy(
        detail =
            state.detail.copy(
                card =
                    state.detail.card.copy(
                        title = getString(DSR.string.impromptu_preview_run_title),
                        body = getString(DSR.string.impromptu_preview_run_body),
                        startsTime = null,
                        participantCount = 3,
                        capacity = 10,
                    ),
                recruitmentDeadlineAt = Instant.parse("2026-03-19T14:59:00Z"),
                openChatUrl = getString(DSR.string.impromptu_preview_run_chat),
            ),
        members = people.copy(participantCount = 3, capacity = 10, members = members),
        canManage = true,
        action = null,
    )
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
internal fun ImpromptuDetailPreview() {
    ImpromptuScreenPreview(LocalContext.current.impromptuDetailPreviewState())
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
internal fun ImpromptuJoinedPreview() {
    ImpromptuScreenPreview(LocalContext.current.impromptuJoinedPreviewState())
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
internal fun ImpromptuHostPreview() {
    ImpromptuScreenPreview(LocalContext.current.impromptuHostPreviewState())
}

@Composable
internal fun ImpromptuScreenPreview(state: ImpromptuDetailState) {
    YappTheme {
        ImpromptuDetailScreen(
            state = state,
            onBack = {},
            onManage = {},
            onAction = {},
            onOpenChat = {},
            onDetailRetry = {},
            onMembersRetry = {},
            onPhotoError = {},
        )
    }
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
internal fun ImpromptuCreateEmptyPreview() {
    YappTheme { ImpromptuCreateScreen(ImpromptuCreateState(), {}) }
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
internal fun ImpromptuCreateFilledPreview() {
    YappTheme { ImpromptuCreateScreen(LocalContext.current.impromptuCreatePreviewState(), {}) }
}

@Preview(widthDp = 393, heightDp = 756)
@Composable
internal fun ImpromptuCreateLaterPreview() {
    val state = LocalContext.current.impromptuCreatePreviewState().copy(isTimeUndecided = true)
    YappTheme { ImpromptuCreateScreen(state, {}) }
}
