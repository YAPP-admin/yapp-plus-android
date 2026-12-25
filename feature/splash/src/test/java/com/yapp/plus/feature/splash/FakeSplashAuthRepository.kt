package com.yapp.plus.feature.splash

import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.auth.repository.AuthRepository
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber

internal class FakeSplashAuthRepository(
    private val checkSession: suspend () -> Boolean,
) : AuthRepository {
    override suspend fun hasStoredSession(): Boolean = checkSession()

    override suspend fun restoreSessionAccess(): SessionAccess =
        if (checkSession()) SessionAccess.Approved else SessionAccess.SignedOut

    override suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult =
        error("Unexpected Google authentication")

    override suspend fun register(
        registrationToken: String,
        name: Name,
        phoneNumber: PhoneNumber,
    ): AuthResult = error("Unexpected registration")
}
