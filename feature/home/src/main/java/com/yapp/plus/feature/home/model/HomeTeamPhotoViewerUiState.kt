package com.yapp.plus.feature.home.model

import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage

internal sealed interface HomeTeamPhotoViewerUiState {
    data object Loading : HomeTeamPhotoViewerUiState

    data object Unavailable : HomeTeamPhotoViewerUiState

    data object Error : HomeTeamPhotoViewerUiState

    data class Content(
        val image: TeamAttendancePhotoImage,
    ) : HomeTeamPhotoViewerUiState
}
