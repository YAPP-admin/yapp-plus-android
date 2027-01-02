package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail

internal data class ImpromptuDetailRouteState(
    val detail: ImpromptuDetail? = null,
    val members: ImpromptuMembersState = ImpromptuMembersState.Loading,
    val isDetailLoading: Boolean = true,
    val isDetailFailed: Boolean = false,
    val isAccessRevoked: Boolean = false,
    val coverUrl: String? = null,
) {
    val screen: ImpromptuDetailState
        get() {
            val loaded = detail
            if (isDetailFailed) return ImpromptuDetailState.Error
            if (loaded == null) return ImpromptuDetailState.Loading
            return ImpromptuDetailState.Content(
                detail = loaded,
                members = members,
                coverUrl = coverUrl,
            )
        }
}
