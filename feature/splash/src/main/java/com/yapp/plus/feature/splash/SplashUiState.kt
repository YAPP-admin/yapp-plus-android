package com.yapp.plus.feature.splash

import com.yapp.plus.domain.auth.model.SessionAccess

internal data class SplashUiState(
    val access: SessionAccess? = null,
    val isUpdateRequired: Boolean = false,
) {
    val hasStoredSession: Boolean?
        get() = access?.let { it != SessionAccess.SignedOut }
}
