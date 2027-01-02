package com.yapp.plus.feature.community.impromptu

internal data class ImpromptuCreateRouteState(
    val form: ImpromptuCreateState = ImpromptuCreateState(),
    val picker: ImpromptuCreateEvent.Picker? = null,
    val isBusy: Boolean = false,
    val createdId: Long? = null,
    val isCreationUnconfirmed: Boolean = false,
    val isEditLoading: Boolean = false,
    val editLoadError: ImpromptuMessage? = null,
)
