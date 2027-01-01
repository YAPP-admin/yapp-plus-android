package com.yapp.plus.feature.community.impromptu

sealed interface ImpromptuMembersState {
    data object Loading : ImpromptuMembersState

    data object Error : ImpromptuMembersState

    data class Content(
        val participantCount: Int,
        val capacity: Int,
        val members: List<ImpromptuMemberUi>,
    ) : ImpromptuMembersState
}
