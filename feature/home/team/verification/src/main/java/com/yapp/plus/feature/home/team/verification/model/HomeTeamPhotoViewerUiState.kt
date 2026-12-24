package com.yapp.plus.feature.home.team.verification.model

import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage

sealed interface HomeTeamPhotoViewerUiState {
    data object Loading : HomeTeamPhotoViewerUiState

    data object Unavailable : HomeTeamPhotoViewerUiState

    data object Error : HomeTeamPhotoViewerUiState

    data class Content(
        val image: TeamAttendancePhotoImage,
    ) : HomeTeamPhotoViewerUiState
}
