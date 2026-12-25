package com.yapp.plus.data.auth.datasource.auth

import com.yapp.plus.domain.auth.model.AuthFailure
import com.yapp.plus.domain.auth.model.RegistrationFieldError
import com.yapp.plus.domain.auth.model.SessionAccess

sealed interface AuthResponseResult {
    class SignedIn(
        val accessToken: String,
        val refreshToken: String,
        val userName: String? = null,
        val access: SessionAccess = SessionAccess.Unavailable,
    ) : AuthResponseResult

    class SignupRequired(
        val registrationToken: String,
    ) : AuthResponseResult

    data class Failed(
        val reason: AuthFailure,
        val fieldErrors: List<RegistrationFieldError> = emptyList(),
    ) : AuthResponseResult
}
