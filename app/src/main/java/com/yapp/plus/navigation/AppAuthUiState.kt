package com.yapp.plus.navigation

import com.yapp.plus.domain.auth.model.SessionAccess

internal data class AppAuthUiState(
    val hasValidatedRestoredDestination: Boolean = false,
    val access: SessionAccess? = null,
    val isReviewBusy: Boolean = false,
    val hasReviewOperationFailed: Boolean = false,
)
