package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail

internal data class ImpromptuDetailRouteState(
    val detail: ImpromptuDetail? = null,
    val members: ImpromptuMembersState = ImpromptuMembersState.Loading,
    val isDetailLoading: Boolean = true,
    val isDetailFailed: Boolean = false,
    val isAccessRevoked: Boolean = false,
    val isChanging: Boolean = false,
    val pendingAction: ImpromptuDetailAction? = null,
    val coverUrl: String? = null,
) {
    val screen: ImpromptuDetailState
        get() {
            val loaded = detail
            if (isDetailFailed) return ImpromptuDetailState.Error
            if (loaded == null) return ImpromptuDetailState.Loading
            val participants = members as? ImpromptuMembersState.Content
            val me = participants?.members?.find { it.participant.isMe }?.participant
            val action =
                when {
                    participants == null || me?.isHost == true -> null
                    me != null -> ImpromptuDetailAction.Cancel
                    else -> ImpromptuDetailAction.Join
                }
            return ImpromptuDetailState.Content(
                detail = loaded,
                members = members,
                action = action,
                isActionEnabled = loaded.card.isRecruiting && !isChanging && !isDetailLoading,
                coverUrl = coverUrl,
            )
        }
}
