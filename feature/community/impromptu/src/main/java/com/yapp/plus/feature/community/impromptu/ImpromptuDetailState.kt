package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail

sealed interface ImpromptuDetailState {
    data object Loading : ImpromptuDetailState

    data object Error : ImpromptuDetailState

    data class Content(
        val detail: ImpromptuDetail,
        val members: ImpromptuMembersState,
        val canManage: Boolean = false,
        val action: ImpromptuDetailAction? = null,
        val isActionEnabled: Boolean = true,
        val coverUrl: String? = null,
    ) : ImpromptuDetailState
}
