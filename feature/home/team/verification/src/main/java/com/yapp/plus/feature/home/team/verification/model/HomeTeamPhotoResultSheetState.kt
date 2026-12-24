package com.yapp.plus.feature.home.team.verification.model

sealed interface HomeTeamPhotoResultSheetState {
    data object Approved : HomeTeamPhotoResultSheetState

    data class Rejected(
        val retryDeadlineLabel: String?,
        val reason: String?,
        val canRetry: Boolean,
        val showStaffContact: Boolean = false,
    ) : HomeTeamPhotoResultSheetState

    data class ConfirmedAbsent(
        val reason: String?,
    ) : HomeTeamPhotoResultSheetState

    data object UploadFailed : HomeTeamPhotoResultSheetState
}
