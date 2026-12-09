package com.yapp.plus.feature.home.model

sealed interface HomeNoticeUiState {
    data object Unavailable : HomeNoticeUiState

    data object Loading : HomeNoticeUiState

    data object Error : HomeNoticeUiState

    data object Empty : HomeNoticeUiState

    data class Content(
        val notices: List<HomeNoticeUiModel>,
    ) : HomeNoticeUiState
}
